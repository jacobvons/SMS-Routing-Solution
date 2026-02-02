#!/bin/bash

# SMS Routing Service Demo Script
# This script demonstrates all functionalities of the SMS Routing Service

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color
BOLD='\033[1m'

# Configuration
BASE_URL="${BASE_URL:-http://localhost:8080}"
TIMEOUT=5

# Helper functions
print_header() {
    echo -e "\n${BOLD}${CYAN}========================================${NC}"
    echo -e "${BOLD}${CYAN}$1${NC}"
    echo -e "${BOLD}${CYAN}========================================${NC}\n"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

# Check if server is running
check_server() {
    print_info "Checking if server is running at ${BASE_URL}..."
    if curl -s --max-time ${TIMEOUT} "${BASE_URL}/actuator/health" > /dev/null 2>&1 || \
       curl -s --max-time ${TIMEOUT} "${BASE_URL}" > /dev/null 2>&1; then
        print_success "Server is running"
        return 0
    else
        print_error "Server is not running or not accessible at ${BASE_URL}"
        print_warning "Please start the server first: ./mvnw spring-boot:run"
        exit 1
    fi
}

# Function to make API calls with pretty printing
api_call() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    
    echo -e "\n${BOLD}${YELLOW}Request:${NC}"
    echo -e "${CYAN}${method} ${BASE_URL}${endpoint}${NC}"
    if [ -n "$data" ]; then
        echo -e "${CYAN}Body:${NC}"
        echo "$data" | jq '.' 2>/dev/null || echo "$data"
    fi
    
    echo -e "\n${BOLD}${YELLOW}Response:${NC}"
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X "${method}" \
            -H "Content-Type: application/json; charset=UTF-8" \
            -d "$data" \
            "${BASE_URL}${endpoint}")
    else
        response=$(curl -s -w "\n%{http_code}" -X "${method}" \
            "${BASE_URL}${endpoint}")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        print_success "HTTP Status: ${http_code}"
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
        echo "$body"
    elif [ "$http_code" -ge 400 ] && [ "$http_code" -lt 500 ]; then
        print_error "HTTP Status: ${http_code}"
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
    else
        print_warning "HTTP Status: ${http_code}"
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
    fi
    
    return 0
}

# Store message IDs for later retrieval
MESSAGE_IDS=()

# Main demo flow
main() {
    print_header "SMS Routing Service - Complete Demo"
    
    # Check server
    check_server
    
    # ============================================
    # 1. Send Messages
    # ============================================
    print_header "1. Sending Messages (POST /messages)"
    
    # Test 1.1: Send SMS to Australia (Telstra)
    print_info "Test 1.1: Send SMS to Australia (+61) - Should route to TELSTRA or OPTUS"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+61491570156",
            "content": "Hello from SMS Routing Service!",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    MESSAGE_ID_1=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$MESSAGE_ID_1" ] && [ "$MESSAGE_ID_1" != "null" ]; then
        MESSAGE_IDS+=("$MESSAGE_ID_1")
        print_success "Message ID stored: $MESSAGE_ID_1"
    fi
    sleep 1
    
    # Test 1.2: Send SMS to New Zealand (Spark)
    print_info "Test 1.2: Send SMS to New Zealand (+64) - Should route to SPARK"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+6421234567",
            "content": "Kia ora from New Zealand!",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    MESSAGE_ID_2=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$MESSAGE_ID_2" ] && [ "$MESSAGE_ID_2" != "null" ]; then
        MESSAGE_IDS+=("$MESSAGE_ID_2")
        print_success "Message ID stored: $MESSAGE_ID_2"
    fi
    sleep 1
    
    # Test 1.3: Send SMS to Global carrier
    print_info "Test 1.3: Send SMS to US (+1) - Should route to GLOBAL"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+12025551234",
            "content": "Hello from USA!",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    MESSAGE_ID_3=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$MESSAGE_ID_3" ] && [ "$MESSAGE_ID_3" != "null" ]; then
        MESSAGE_IDS+=("$MESSAGE_ID_3")
        print_success "Message ID stored: $MESSAGE_ID_3"
    fi
    sleep 1
    
    # Test 1.4: Send MMS message
    print_info "Test 1.4: Send MMS message"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+61491570156",
            "content": "This is an MMS message with media",
            "format": "MMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    MESSAGE_ID_4=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$MESSAGE_ID_4" ] && [ "$MESSAGE_ID_4" != "null" ]; then
        MESSAGE_IDS+=("$MESSAGE_ID_4")
        print_success "Message ID stored: $MESSAGE_ID_4"
    fi
    sleep 1
    
    # Test 1.5: Send message with Unicode content
    print_info "Test 1.5: Send message with Unicode content (Chinese, Arabic, emojis)"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+61491570156",
            "content": "你好世界 🌍 مرحبا",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    MESSAGE_ID_5=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$MESSAGE_ID_5" ] && [ "$MESSAGE_ID_5" != "null" ]; then
        MESSAGE_IDS+=("$MESSAGE_ID_5")
        print_success "Message ID stored: $MESSAGE_ID_5"
    fi
    sleep 1
    
    # Test 1.6: Invalid request - missing destination_number
    print_info "Test 1.6: Invalid request - missing destination_number (should return 400)"
    response=$(curl -s -w "\n%{http_code}" -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "content": "Hello world",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    if [ "$http_code" -eq 400 ]; then
        print_success "Correctly returned 400 Bad Request"
    else
        print_error "Expected 400, got ${http_code}"
    fi
    echo "$body" | jq '.' 2>/dev/null || echo "$body"
    sleep 1
    
    # Test 1.7: Invalid request - invalid phone number format
    print_info "Test 1.7: Invalid request - invalid phone number format (should return 400)"
    response=$(curl -s -w "\n%{http_code}" -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "invalid-phone",
            "content": "Hello world",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    if [ "$http_code" -eq 400 ]; then
        print_success "Correctly returned 400 Bad Request"
    else
        print_error "Expected 400, got ${http_code}"
    fi
    echo "$body" | jq '.' 2>/dev/null || echo "$body"
    sleep 1
    
    # ============================================
    # 2. Get Message Status
    # ============================================
    print_header "2. Retrieving Message Status (GET /messages/{id})"
    
    # Test 2.1: Get valid message status
    if [ -n "$MESSAGE_ID_1" ] && [ "$MESSAGE_ID_1" != "null" ]; then
        print_info "Test 2.1: Get status for message ID: $MESSAGE_ID_1"
        response=$(curl -s "${BASE_URL}/messages/${MESSAGE_ID_1}")
        echo "$response" | jq '.' 2>/dev/null || echo "$response"
        sleep 1
    fi
    
    # Test 2.2: Get another message status
    if [ -n "$MESSAGE_ID_2" ] && [ "$MESSAGE_ID_2" != "null" ]; then
        print_info "Test 2.2: Get status for message ID: $MESSAGE_ID_2"
        response=$(curl -s "${BASE_URL}/messages/${MESSAGE_ID_2}")
        echo "$response" | jq '.' 2>/dev/null || echo "$response"
        sleep 1
    fi
    
    # Test 2.3: Invalid UUID format
    print_info "Test 2.3: Invalid UUID format (should return 400)"
    response=$(curl -s -w "\n%{http_code}" "${BASE_URL}/messages/invalid-id")
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    if [ "$http_code" -eq 400 ]; then
        print_success "Correctly returned 400 Bad Request"
    else
        print_error "Expected 400, got ${http_code}"
    fi
    echo "$body" | jq '.' 2>/dev/null || echo "$body"
    sleep 1
    
    # Test 2.4: Non-existent message ID
    print_info "Test 2.4: Non-existent message ID (should return 404)"
    fake_uuid="550e8400-e29b-41d4-a716-446655440000"
    response=$(curl -s -w "\n%{http_code}" "${BASE_URL}/messages/${fake_uuid}")
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    if [ "$http_code" -eq 404 ]; then
        print_success "Correctly returned 404 Not Found"
    else
        print_error "Expected 404, got ${http_code}"
    fi
    echo "$body" | jq '.' 2>/dev/null || echo "$body"
    sleep 1
    
    # ============================================
    # 3. Opt-out Management
    # ============================================
    print_header "3. Opt-out Management (POST /optout/{phoneNumber})"
    
    # Test 3.1: Opt out a phone number
    print_info "Test 3.1: Opt out phone number +61491570156"
    response=$(curl -s -X POST "${BASE_URL}/optout/+61491570156")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    sleep 1
    
    # Test 3.2: Send message to opted-out number (should be BLOCKED)
    print_info "Test 3.2: Send message to opted-out number (should be BLOCKED)"
    response=$(curl -s -X POST \
        -H "Content-Type: application/json; charset=UTF-8" \
        -d '{
            "destination_number": "+61491570156",
            "content": "This message should be blocked",
            "format": "SMS"
        }' \
        "${BASE_URL}/messages")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    BLOCKED_MESSAGE_ID=$(echo "$response" | jq -r '.id' 2>/dev/null)
    if [ -n "$BLOCKED_MESSAGE_ID" ] && [ "$BLOCKED_MESSAGE_ID" != "null" ]; then
        MESSAGE_IDS+=("$BLOCKED_MESSAGE_ID")
        status=$(echo "$response" | jq -r '.status' 2>/dev/null)
        if [ "$status" = "BLOCKED" ]; then
            print_success "Message correctly blocked (status: BLOCKED)"
        else
            print_warning "Expected BLOCKED status, got: $status"
        fi
    fi
    sleep 1
    
    # Test 3.3: Opt out another number
    print_info "Test 3.3: Opt out phone number +6421234567"
    response=$(curl -s -X POST "${BASE_URL}/optout/+6421234567")
    echo "$response" | jq '.' 2>/dev/null || echo "$response"
    sleep 1
    
    # Test 3.4: Verify blocked message status
    if [ -n "$BLOCKED_MESSAGE_ID" ] && [ "$BLOCKED_MESSAGE_ID" != "null" ]; then
        print_info "Test 3.4: Verify blocked message status"
        response=$(curl -s "${BASE_URL}/messages/${BLOCKED_MESSAGE_ID}")
        echo "$response" | jq '.' 2>/dev/null || echo "$response"
        sleep 1
    fi
    
    # ============================================
    # 4. Summary
    # ============================================
    print_header "4. Demo Summary"
    
    print_success "Demo completed successfully!"
    echo -e "\n${BOLD}Message IDs created during demo:${NC}"
    for i in "${!MESSAGE_IDS[@]}"; do
        echo -e "${CYAN}  $((i+1)). ${MESSAGE_IDS[$i]}${NC}"
    done
    
    echo -e "\n${BOLD}Test Coverage:${NC}"
    echo -e "  ${GREEN}✓${NC} Send messages to different carriers (AU, NZ, Global)"
    echo -e "  ${GREEN}✓${NC} Send different message formats (SMS, MMS)"
    echo -e "  ${GREEN}✓${NC} Send messages with Unicode content"
    echo -e "  ${GREEN}✓${NC} Retrieve message status"
    echo -e "  ${GREEN}✓${NC} Handle invalid requests (validation errors)"
    echo -e "  ${GREEN}✓${NC} Handle non-existent message IDs"
    echo -e "  ${GREEN}✓${NC} Opt-out phone numbers"
    echo -e "  ${GREEN}✓${NC} Block messages to opted-out numbers"
    
    echo -e "\n${BOLD}You can retrieve any message status using:${NC}"
    echo -e "${CYAN}  curl ${BASE_URL}/messages/{message-id}${NC}"
    
    print_header "Demo Complete"
}

# Run the demo
main

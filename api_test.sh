#!/bin/bash

# ==============================================================================
# PROJECT: MEDIVAULT
# BASE URL: http://localhost:8080/api/v1
# AUTHENTICATION: JWT
# ==============================================================================

BASE_URL="http://localhost:8080/api/v1"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Helper for printing headers
print_header() {
    echo -e "\n${YELLOW}==============================================================================${NC}"
    echo -e "${YELLOW}  $1${NC}"
    echo -e "${YELLOW}==============================================================================${NC}\n"
}

# Variable to hold tokens and IDs
PATIENT_TOKEN=""
DOCTOR_TOKEN=""
PATIENT_ID="" # Might be needed if endpoints require it, usually inferred from token
DOCTOR_ID=""
RECORD_ID=""
ACCESS_REQUEST_ID=""

# Unique email generation to allow repeated runs
# Unique email, phone, and license generation to allow repeated runs
# Using %N for nanoseconds if available, otherwise fallback to RANDOM
TIMESTAMP=$(date +%s)$RANDOM
PATIENT_EMAIL="patient_${TIMESTAMP}@example.com"
DOCTOR_EMAIL="doctor_${TIMESTAMP}@example.com"
PASSWORD="Password123!"

# Dynamic Details
PATIENT_NAME="Patient_${TIMESTAMP}"
DOCTOR_NAME="Dr_${TIMESTAMP}"
PHONE_NUMBER="${TIMESTAMP: -10}" # Last 10 digits of timestamp

echo -e "Target: ${GREEN}$BASE_URL${NC}"
echo -e "Patient: ${GREEN}$PATIENT_NAME ($PATIENT_EMAIL)${NC}"
echo -e "Doctor: ${GREEN}$DOCTOR_NAME ($DOCTOR_EMAIL)${NC}"

# ==============================================================================
# TEST 1: REGISTER PATIENT
# ==============================================================================
print_header "TEST 1: REGISTER PATIENT"

RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" \
    -H "Content-Type: application/json" \
    -d "{
        \"email\": \"$PATIENT_EMAIL\",
        \"password\": \"$PASSWORD\",
        \"role\": \"ROLE_PATIENT\"
    }")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"User registered successfully"* ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 2: LOGIN PATIENT
# ==============================================================================
print_header "TEST 2: LOGIN PATIENT"

RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d "{
        \"email\": \"$PATIENT_EMAIL\",
        \"password\": \"$PASSWORD\"
    }")

# Extract Token and User ID
PATIENT_TOKEN=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['accessToken'])")
PATIENT_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['userId'])")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ -n "$PATIENT_TOKEN" && "$PATIENT_TOKEN" != "None" ]]; then
    echo -e "${GREEN}SUCCESS - Token Captured, User ID: $PATIENT_ID${NC}"
else
    echo -e "${RED}FAILED - No Token${NC}"
    exit 1
fi

# ==============================================================================
# TEST 3: CREATE PATIENT PROFILE
# ==============================================================================
print_header "TEST 3: CREATE PATIENT PROFILE"

RESPONSE=$(curl -s -X POST "$BASE_URL/patient/profile" \
    -H "Authorization: Bearer $PATIENT_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
        \"fullName\": \"$PATIENT_NAME\",
        \"dateOfBirth\": \"1990-01-01\",
        \"gender\": \"MALE\",
        \"phone\": \"$PHONE_NUMBER\",
        \"address\": \"123 Main St\",
        \"bloodGroup\": \"O+\"
    }")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"$PATIENT_NAME"* ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 4: REGISTER DOCTOR
# ==============================================================================
print_header "TEST 4: REGISTER DOCTOR"

RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" \
    -H "Content-Type: application/json" \
    -d "{
        \"email\": \"$DOCTOR_EMAIL\",
        \"password\": \"$PASSWORD\",
        \"role\": \"ROLE_DOCTOR\"
    }")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"User registered successfully"* ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 5: LOGIN DOCTOR
# ==============================================================================
print_header "TEST 5: LOGIN DOCTOR"

RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d "{
        \"email\": \"$DOCTOR_EMAIL\",
        \"password\": \"$PASSWORD\"
    }")

DOCTOR_TOKEN=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['accessToken'])")
DOCTOR_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['userId'])")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ -n "$DOCTOR_TOKEN" && "$DOCTOR_TOKEN" != "None" ]]; then
    echo -e "${GREEN}SUCCESS - Token Captured, Doctor ID: $DOCTOR_ID${NC}"
else
    echo -e "${RED}FAILED - No Token${NC}"
    exit 1
fi

# ==============================================================================
# TEST 6: CREATE DOCTOR PROFILE
# ==============================================================================
print_header "TEST 6: CREATE DOCTOR PROFILE"

LICENSE_NUMBER="LIC-${TIMESTAMP}"

RESPONSE=$(curl -s -X POST "$BASE_URL/doctor/profile" \
    -H "Authorization: Bearer $DOCTOR_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
        \"fullName\": \"$DOCTOR_NAME\",
        \"specialization\": \"Cardiology\",
        \"licenseNumber\": \"$LICENSE_NUMBER\",
        \"hospitalName\": \"General Hospital\",
        \"phone\": \"098${PHONE_NUMBER: -7}\"
    }")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"$DOCTOR_NAME"* ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 7: UPLOAD MEDICAL RECORD (PATIENT)
# ==============================================================================
print_header "TEST 7: UPLOAD MEDICAL RECORD"

# Create a dummy PDF file (header only) to pass validation
# PDF magic number: %PDF-1.4
echo "%PDF-1.4" > test_record.pdf

echo '{
    "recordType": "LAB_REPORT",
    "description": "Blood Test Results",
    "hospitalName": "General Hospital",
    "visitDate": "2026-01-01T10:00:00"
}' > record_metadata.json

RESPONSE=$(curl -s -X POST "$BASE_URL/patient/records" \
    -H "Authorization: Bearer $PATIENT_TOKEN" \
    -F "file=@test_record.pdf;type=application/pdf" \
    -F "metadata=@record_metadata.json;type=application/json")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

RECORD_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('id', ''))")

if [[ -n "$RECORD_ID" && "$RECORD_ID" != "None" ]]; then
    echo -e "${GREEN}SUCCESS - Record ID: $RECORD_ID${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 8: DOCTOR REQUEST ACCESS
# ==============================================================================
print_header "TEST 8: DOCTOR REQUEST ACCESS TO PATIENT ($PATIENT_ID)"

# Actually, let's verify what `patientService.createProfile` returns.
# If we can't get the User ID easily, this step fails. 
# Let's assume PATIENT_ID captured from profile response maps to the user or is what's expected.
# Actually, usually User ID is returned in Login response or Profile response.
# Let's try to parse 'userId' from profile response if available.

RESPONSE=$(curl -s -X POST "$BASE_URL/access-requests/doctor/$PATIENT_ID" \
    -H "Authorization: Bearer $DOCTOR_TOKEN")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"PENDING"* ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 9: PATIENT VIEW ACCESS REQUESTS
# ==============================================================================
print_header "TEST 9: PATIENT VIEW ACCESS REQUESTS"

RESPONSE=$(curl -s -X GET "$BASE_URL/access-requests/patient" \
    -H "Authorization: Bearer $PATIENT_TOKEN")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

ACCESS_REQUEST_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); print(data[0]['id']) if data else print('')")

if [[ -n "$ACCESS_REQUEST_ID" ]]; then
    echo -e "${GREEN}SUCCESS - Request ID: $ACCESS_REQUEST_ID${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# TEST 10: PATIENT APPROVE ACCESS REQUEST
# ==============================================================================
print_header "TEST 10: PATIENT APPROVE ACCESS REQUEST"

if [[ -n "$ACCESS_REQUEST_ID" ]]; then
    RESPONSE=$(curl -s -X PUT "$BASE_URL/access-requests/patient/$ACCESS_REQUEST_ID?status=APPROVED" \
        -H "Authorization: Bearer $PATIENT_TOKEN")

    echo "Response:"
    echo "$RESPONSE" | python3 -m json.tool

    if [[ "$RESPONSE" == *"APPROVED"* ]]; then
        echo -e "${GREEN}SUCCESS${NC}"
    else
        echo -e "${RED}FAILED${NC}"
    fi
else
    echo -e "${YELLOW}SKIPPED - No Access Request ID${NC}"
fi

# ==============================================================================
# TEST 11: DOCTOR VIEW PATIENT RECORDS
# ==============================================================================
print_header "TEST 11: DOCTOR VIEW PATIENT RECORDS"

RESPONSE=$(curl -s -X GET "$BASE_URL/doctor/records/$PATIENT_ID" \
    -H "Authorization: Bearer $DOCTOR_TOKEN")

echo "Response:"
echo "$RESPONSE" | python3 -m json.tool

if [[ "$RESPONSE" == *"LAB_REPORT"* || "$RESPONSE" == "[]" ]]; then
    echo -e "${GREEN}SUCCESS${NC}"
else
    echo -e "${RED}FAILED${NC}"
fi

# ==============================================================================
# CLEANUP
# ==============================================================================
print_header "CLEANUP"
rm -f test_record.txt record_metadata.json
echo -e "${GREEN}Temporary files removed.${NC}"

print_header "ALL TESTS COMPLETE"

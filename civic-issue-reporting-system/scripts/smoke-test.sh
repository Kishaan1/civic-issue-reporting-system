#!/usr/bin/env bash
# End-to-end smoke test against a RUNNING backend (default http://localhost:8080).
# Requires: curl, python3. Usage: ./scripts/smoke-test.sh [base_url]
# Admin credentials come from ADMIN_EMAIL / ADMIN_PASSWORD (same defaults as the backend).
BASE="${1:-http://localhost:8080}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin@civic.local}"; ADMIN_PASSWORD="${ADMIN_PASSWORD:-Admin@12345}"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
PASS=0; FAIL=0
RUN=$(date +%s)
check() { # name expected actual
  if [ "$2" = "$3" ]; then echo "PASS  $1"; PASS=$((PASS+1)); else echo "FAIL  $1 (expected $2, got $3)"; FAIL=$((FAIL+1)); fi; }
code() { curl -s -o "$T/body" -w '%{http_code}' "$@"; }
json() { python3 -c "import json,sys;d=json.load(open('$T/body'));print(eval(sys.argv[1]))" "$1" 2>/dev/null; }

A="a$RUN@test.com"; B="b$RUN@test.com"; PW="Passw0rd1"
reg() { code -X POST "$BASE/api/auth/register" -H 'Content-Type: application/json' -d "{\"name\":\"Test $1\",\"email\":\"$1\",\"password\":\"$PW\"}"; }
check "TC01 register valid" 201 "$(reg $A)"
check "TC02 register duplicate email" 409 "$(reg $A)"
reg $B >/dev/null
check "TC03 login correct" 200 "$(code -c $T/a -X POST $BASE/api/auth/login -H 'Content-Type: application/json' -d "{\"email\":\"$A\",\"password\":\"$PW\"}")"
check "TC04 login wrong password" 401 "$(code -X POST $BASE/api/auth/login -H 'Content-Type: application/json' -d "{\"email\":\"$A\",\"password\":\"wrong\"}")"
code -c $T/b -X POST $BASE/api/auth/login -H 'Content-Type: application/json' -d "{\"email\":\"$B\",\"password\":\"$PW\"}" >/dev/null
code -c $T/adm -X POST $BASE/api/auth/login -H 'Content-Type: application/json' -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}" >/dev/null

python3 - "$T" <<'PY'
import sys,struct,zlib
t=sys.argv[1]
def chunk(k,d): c=struct.pack('>I',len(d))+k+d; return c+struct.pack('>I',zlib.crc32(k+d)&0xffffffff)
png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',1,1,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(b'\x00\xff\x00\x00'))+chunk(b'IEND',b'')
open(t+'/ok.png','wb').write(png); open(t+'/fake.png','wb').write(b'not an image at all')
PY
sub() { code -b $T/a -X POST $BASE/api/complaints -F category=POTHOLE -F "title=$1" -F "description=Deep pothole near the market" -F "location=Main Road" "${@:2}"; }
check "TC05 submit valid + photo" 201 "$(sub 'Pothole on Main Road' -F image=@$T/ok.png)"
REF=$(json "d['referenceCode']"); CID=$(json "d['id']")
check "TC05b initial status PENDING" PENDING "$(json "d['status']")"
check "TC08 reference format" 1 "$(echo "$REF" | grep -Ec '^CIVIC-[0-9]{4}-[0-9]{5}$')"
sub 'Second complaint' >/dev/null; REF2=$(json "d['referenceCode']")
check "TC08b references are unique" 1 "$([ "$REF" != "$REF2" ] && echo 1 || echo 0)"
check "TC06 submit missing fields" 400 "$(code -b $T/a -X POST $BASE/api/complaints -F category=POTHOLE -F title=)"
check "TC07 submit fake image" 400 "$(sub 'Bad image test' -F image=@$T/fake.png)"
check "TC09 citizen lists own complaints" 200 "$(code -b $T/a $BASE/api/complaints/my)"
check "TC10 other citizen blocked (by id)" 403 "$(code -b $T/b $BASE/api/complaints/$CID)"
check "TC10b other citizen blocked (by ref)" 403 "$(code -b $T/b $BASE/api/complaints/track/$REF)"
check "TC11 admin lists all complaints" 200 "$(code -b $T/adm $BASE/api/admin/complaints)"
check "TC12 admin updates status" 200 "$(code -b $T/adm -X PATCH $BASE/api/admin/complaints/$CID/status -H 'Content-Type: application/json' -d '{"status":"IN_PROGRESS","remarks":"Crew assigned"}')"
check "TC13 history has 2 entries" 2 "$(json "len(d['history'])")"
code -b $T/a $BASE/api/complaints/track/$REF >/dev/null
check "TC14 citizen sees latest status" IN_PROGRESS "$(json "d['status']")"
check "TC14b citizen sees admin remark" "Crew assigned" "$(json "d['history'][-1]['remarks']")"
check "TC15 citizen blocked from admin API" 403 "$(code -b $T/a $BASE/api/admin/summary)"
check "TC15b citizen cannot change status" 403 "$(code -b $T/a -X PATCH $BASE/api/admin/complaints/$CID/status -H 'Content-Type: application/json' -d '{"status":"RESOLVED"}')"
check "TC15c anonymous blocked" 401 "$(code $BASE/api/complaints/my)"
code -b $T/adm $BASE/api/admin/summary >/dev/null; TOTAL=$(json "d['total']")
code -b $T/adm $BASE/api/admin/complaints >/dev/null; LISTED=$(json "len(d)")
check "TC16 dashboard total equals list size" "$LISTED" "$TOTAL"
echo; echo "Passed: $PASS  Failed: $FAIL"; [ $FAIL -eq 0 ]

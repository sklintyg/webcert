# Turns a recording proxy's export, `PUT /mockserver/retrieve?type=RECORDED_EXPECTATIONS&format=JSON`,
# into a fixture: docs/integration-test/capture.md runs it, and a fixture is its output, never edited.
#
# A recorded expectation matches every header of the one request it recorded (a random trace id, the
# proxy's host) and answers once. It is reduced to what a replay matches and answers: the method,
# path, query and body of the request, the body without its raw bytes; the status, Content-Type
# (named in any case) and body of the response; one expectation per request, answering any number
# of times, or, for a request recorded with different answers, one per run of equal answers (below).
#
# A request whose body is XML, a SOAP operation, keeps no body: its body carries the run's time and
# ids, and every operation has a path of its own. A test asserts on the body the MockServer received.
#
# A request to certificate-print-service's prints, a path under `/api/print/`, is matched on its
# `metadata.typeId` and `metadata.version` alone (`ONLY_MATCHING_FIELDS`), the rest of its body
# dropped: every general print, whatever its type, shares `/api/print/general`, and the rest carries
# the certificate's id, the run's signing date and, in `fileName`, the minute of the print. A test
# asserts on the body the MockServer received.
#
# A request whose JSON body carries `signatureXml`, Webcert's sign request to certificate-service, is
# matched on its other fields alone (`ONLY_MATCHING_FIELDS`): the signature's XML declares its
# namespaces under prefixes that differ between the JVM that captured it and the suite's. A test
# asserts on the signature the MockServer received.
#
# A list request's date floor, which Webcert sets three months before the day it runs, is dropped,
# and the request is matched on its other fields alone (`ONLY_MATCHING_FIELDS`), so the fixture
# answers on any day: certificate-service's `certificatesQueryCriteria.from` and
# `messagesQueryCriteria.sentDateFrom`, and intygstjanst's `fromDate` on its certificate list. No
# other field is touched: a certificate's own `from`, such as a sick-leave period's, stays matched.
#
# A request recorded with different answers is replayed in recorded order: one expectation per run of
# equal answers, answering as many times as the run was recorded, and the last any number of times.
#
# With `--arg certificateId <id>`, the id Webcert minted in the capture is written as
# `${certificateId}` wherever it occurs, which `MockServerFixtures` fills with the test's id; a
# response body that carries it loses its raw bytes, which would still answer the captured id.
# Without the argument nothing is substituted.
def content_type: [(.headers // {}) | to_entries[] | select(.key | ascii_downcase == "content-type") | .value][0];

def without_raw_bytes_of($id):
  if $id != "" and .rawBytes and (.rawBytes | @base64d | contains($id)) then del(.rawBytes) else . end;

def with_placeholder($id):
  if $id == "" then . else walk(if type == "string" then split($id) | join("${certificateId}") else . end) end;

def matched_without_signature:
  if (.json | type) == "object" and (.json | has("signatureXml"))
  then .json |= del(.signatureXml) | .matchType = "ONLY_MATCHING_FIELDS"
  else . end;

def list_date_floors($path):
  [["certificatesQueryCriteria", "from"], ["messagesQueryCriteria", "sentDateFrom"]]
  + (if $path | test("/internalapi/certificatelist/") then [["fromDate"]] else [] end);

def matched_without_list_date_floor($path):
  if (.json | type) == "object"
  then ([list_date_floors($path)[] as $floor
         | select((try (.json | getpath($floor)) catch null) != null) | $floor]) as $found
       | if ($found | length) > 0
         then .json |= delpaths($found) | .matchType = "ONLY_MATCHING_FIELDS"
         else . end
  else . end;

def matched_on_print_type($path):
  if ($path | startswith("/api/print/")) and (.json | type) == "object"
  then .json |= { metadata: (.metadata | { typeId, version }) } | .matchType = "ONLY_MATCHING_FIELDS"
  else . end;

def keeps_body: .body and .body.type != "XML";

def runs: reduce .[] as $answer ([]; if length > 0 and .[-1].answer == $answer
                                     then .[-1].count += 1
                                     else . + [{ answer: $answer, count: 1 }] end);

($ARGS.named.certificateId // "") as $id
| [ .[]
    | { httpRequest: ({ method: .httpRequest.method, path: .httpRequest.path }
                      + (if .httpRequest.queryStringParameters then { queryStringParameters: .httpRequest.queryStringParameters } else {} end)
                      + (if .httpRequest | keeps_body then { body: (.httpRequest.path as $path | .httpRequest.body | del(.rawBytes) | matched_on_print_type($path) | matched_without_signature | matched_without_list_date_floor($path)) } else {} end)),
        httpResponse: ({ statusCode: .httpResponse.statusCode }
                      + (.httpResponse | content_type | if . then { headers: { "Content-Type": . } } else {} end)
                      + (if .httpResponse.body then { body: (.httpResponse.body | without_raw_bytes_of($id)) } else {} end)) } ]
| group_by(.httpRequest)
| map(.[0].httpRequest as $request
      | (map(.httpResponse) | runs) as $runs
      | $runs | to_entries[]
      | { httpRequest: $request,
          httpResponse: .value.answer,
          times: (if .key == ($runs | length) - 1 then { unlimited: true } else { remainingTimes: .value.count } end) })
| with_placeholder($id)

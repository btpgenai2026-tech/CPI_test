import com.sap.gateway.ip.core.customdev.util.Message
import java.nio.charset.Charset
import groovy.json.JsonOutput

Message processData(Message message) {
    String httpQuery = message.getHeader('CamelHttpQuery', String)

    if (httpQuery) {
        // 1. Decode and clean the query string
        String decodedQuery = URLDecoder.decode(httpQuery, Charset.defaultCharset().name()).replace("\$", "")
        
        // 2. Break into key=value tokens
        List<String> pairs = decodedQuery.tokenize('&')
        
        List<Map<String, String>> recordsList = []
        Map<String, String> currentRecord = [:]

        // 3. Loop through parameters and dynamically group them into records
        pairs.each { pair ->
            def keyValue = pair.tokenize('=')
            if (keyValue.size() == 2) {
                String key = keyValue[0]
                String value = keyValue[1]

                // If the key already exists in the current block, it means a new record block has started
                if (currentRecord.containsKey(key)) {
                    recordsList.add(currentRecord)
                    currentRecord = [:] // Start a brand new record block
                }
                currentRecord.put(key, value)
            }
        }
        // Add the last remaining record block to the list
        if (!currentRecord.isEmpty()) {
            recordsList.add(currentRecord)
        }

        // 4. Convert the grouped list into a JSON Array payload
        String jsonPayload = JsonOutput.toJson(recordsList)
        String prettyJsonPayload = JsonOutput.prettyPrint(jsonPayload)

        // 5. Update message body and header
        message.setBody(prettyJsonPayload)
        message.setHeader("Content-Type", "application/json")
        
        // 6. Optional: Save the overall raw count/list as a property if needed downstream
        message.setProperty("TotalRecordsCount", recordsList.size().toString())
    }

    return message
}
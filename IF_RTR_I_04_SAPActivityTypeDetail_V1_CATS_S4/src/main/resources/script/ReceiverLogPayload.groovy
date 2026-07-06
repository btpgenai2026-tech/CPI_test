import com.sap.gateway.ip.core.customdev.util.Message;

def Message processData(Message message) {
    def pMap = message.getProperties();
    
    // Use safe navigation (?.) and explicit null checking
    def enableLogging = pMap.get("Enable_Logging")
    
    if (enableLogging != null && enableLogging.toString().equalsIgnoreCase("True")) {
       def body = message.getBody(java.lang.String);
       def messageLog = messageLogFactory.getMessageLog(message);
       
       if (messageLog != null) {
           messageLog.addAttachmentAsString("Receiver Payload", body, 'text/xml');
       }
    }
 
    return message;
}
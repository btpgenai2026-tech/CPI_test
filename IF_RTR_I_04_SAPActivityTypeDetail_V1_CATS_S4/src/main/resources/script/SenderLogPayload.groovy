import com.sap.gateway.ip.core.customdev.util.Message;


def Message processData(Message message) {

    //Body 

    def pMap = message.getProperties();

    if(pMap.get("Enable_Logging").equalsIgnoreCase("True")){

       def body = message.getBody(java.lang.String);

       def messageLog = messageLogFactory.getMessageLog(message);

       messageLog.addAttachmentAsString("Sender Payload",body,'text/xml');

    }
 
 
    return message;
 
}
 

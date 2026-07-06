import com.sap.gateway.ip.core.customdev.util.Message
import com.sap.it.api.ITApiFactory
import com.sap.it.api.mapping.ValueMappingApi

def Message processData(Message message) {

    def msgType = message.getProperty("messageType")
    def idocType = message.getProperty("IDOCType")

    def routingKey = "${msgType}_${idocType}"

    def valueMapApi = ITApiFactory.getApi(ValueMappingApi.class, null)

    def receiver = valueMapApi.getMappedValue(
            "IDOC",
            "ROUTING",
            routingKey,
            "CPI",
            "Receiver"
    )

    message.setProperty("routingKey", routingKey)
    message.setProperty("receiverSystem", receiver)

    return message
}
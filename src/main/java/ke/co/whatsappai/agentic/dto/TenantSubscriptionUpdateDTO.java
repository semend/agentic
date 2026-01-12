package ke.co.whatsappai.agentic.dto;

import lombok.Data;

@Data
public class TenantSubscriptionUpdateDTO {

    private String organizationName;
    private String phone;
    private String phoneNumberId;
    private String endpoint;
    private String authType;
    private String authToken;
    private String headersJson;
    private String bodyTemplateJson;
    private String replyTemplate;
    private String requestFieldsJson;
    private String responseFieldsJson;
    private String tenantCallbackUrl;
    private String logoUrl;       // for update
    private Boolean active;       // for update

    // Enterprise fields if needed:
    private String wabaId;
    private String businessName;
    private String industry;
    private String environment;
    private String apiVersion;
    private String outboundWebhook;
    private String aiMode;
    private Boolean enableAuditLogs;
    private Boolean enableMessageHistory;


}

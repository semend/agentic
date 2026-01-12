package ke.co.whatsappai.agentic.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;


@Data
public class TenantSubscriptionDTO {

        private String tenantCallbackUrl; // maps to entity.endpoint
        private String authType;           // bearer, basic, none
        private String authToken;          // token/credentials if applicable
        private List<FieldDTO> requestFields;
        private List<FieldDTO> responseFields;
        private String replyTemplate;      // maps to entity.replyTemplate
        private MultipartFile logo;        // optional uploaded file
        private String bodyTemplateJson;
        private String requestFieldsJson;
        private String responseFieldsJson;

        @NotBlank
        private String organizationName;

        @NotBlank
        private String phone;

        @NotBlank
        private String phoneNumberId;

        private String endpoint;

        private String headersJson;

        @NotBlank
        private String industry;


}

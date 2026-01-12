package ke.co.whatsappai.agentic.dto;

import lombok.Data;

@Data
public class FieldDTO {
    private String id;              // optional: unique field ID
    private String key;             // field name/key
    private String source;          // "message", "fixed", "hidden" (for request fields)
}

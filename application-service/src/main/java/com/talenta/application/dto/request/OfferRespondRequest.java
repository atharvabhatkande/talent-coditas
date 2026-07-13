package com.talenta.application.dto.request;

import com.talenta.application.enums.OfferStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.talenta.application.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferRespondRequest {

    @NotNull(message = NOT_NULL)
    private OfferStatus status;
}

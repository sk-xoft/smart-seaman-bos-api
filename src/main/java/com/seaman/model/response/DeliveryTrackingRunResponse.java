package com.seaman.model.response;

import lombok.Value;

@Value
public class DeliveryTrackingRunResponse {
    int checked;
    int delivered;
    int failed;
}

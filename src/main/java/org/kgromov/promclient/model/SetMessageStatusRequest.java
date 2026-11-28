package org.kgromov.promclient.model;

import java.util.List;

public record SetMessageStatusRequest(String status, List<Long> ids) {
}

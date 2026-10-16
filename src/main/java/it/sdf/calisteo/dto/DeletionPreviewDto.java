package it.sdf.calisteo.dto;

import java.util.List;

public record DeletionPreviewDto(String message, List<String> details, boolean allowed, String reason) {
}

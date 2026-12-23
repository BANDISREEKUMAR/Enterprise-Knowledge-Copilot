package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DocumentChunkingService {

	private final int chunkSize;

	private final int chunkOverlap;

	public DocumentChunkingService(@Value("${app.document-chunking.chunk-size:1200}") int chunkSize,
			@Value("${app.document-chunking.chunk-overlap:200}") int chunkOverlap) {

		if (chunkSize <= 0) {
			throw new IllegalArgumentException("Chunk size must be greater than zero.");
		}

		if (chunkOverlap < 0 || chunkOverlap >= chunkSize) {
			throw new IllegalArgumentException("Chunk overlap must be non-negative and smaller than chunk size.");
		}

		this.chunkSize = chunkSize;
		this.chunkOverlap = chunkOverlap;
	}

	public List<String> chunk(String extractedText) {

		if (extractedText == null || extractedText.isBlank()) {
			return List.of();
		}

		String text = normalize(extractedText);

		List<String> chunks = new ArrayList<>();

		int start = 0;

		while (start < text.length()) {

			int end = Math.min(start + chunkSize, text.length());

			if (end < text.length()) {

				int boundary = findBoundary(text, start, end);

				if (boundary > start + (chunkSize / 2)) {
					end = boundary;
				}
			}

			String chunk = text.substring(start, end).trim();

			if (!chunk.isBlank()) {
				chunks.add(chunk);
			}

			if (end >= text.length()) {
				break;
			}

			int nextStart = Math.max(start + 1, end - chunkOverlap);

			while (nextStart < end && !Character.isWhitespace(text.charAt(nextStart))) {
				nextStart++;
			}

			while (nextStart < text.length() && Character.isWhitespace(text.charAt(nextStart))) {
				nextStart++;
			}

			if (nextStart <= start) {
				nextStart = end;
			}

			start = nextStart;
		}

		return chunks;
	}

	private int findBoundary(String text, int start, int end) {

		int newlineBoundary = text.lastIndexOf('\n', end);

		int spaceBoundary = text.lastIndexOf(' ', end);

		int tabBoundary = text.lastIndexOf('\t', end);

		int boundary = Math.max(newlineBoundary, Math.max(spaceBoundary, tabBoundary));

		return boundary > start ? boundary : end;
	}

	private String normalize(String text) {

		return text.replace("\r\n", "\n").replace('\r', '\n').replaceAll("\\n{3,}", "\n\n").trim();
	}
}

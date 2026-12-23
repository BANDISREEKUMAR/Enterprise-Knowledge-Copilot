package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.extraction;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import net.sourceforge.tess4j.Tesseract;

@Service
public class DocumentTextExtractionService {

	private final String tessdataPath;

	private final String ocrLanguage;

	public DocumentTextExtractionService(@Value("${TESSDATA_PATH:}") String tessdataPath,
			@Value("${TESSERACT_LANGUAGE:eng}") String ocrLanguage) {

		this.tessdataPath = tessdataPath;
		this.ocrLanguage = ocrLanguage;
	}

	public String extract(String filename, InputStream inputStream) throws Exception {

		if (filename == null || !filename.contains(".")) {
			throw new IllegalArgumentException("Document filename or extension is invalid.");
		}

		String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();

		byte[] fileBytes = inputStream.readAllBytes();

		String extractedText = switch (extension) {

		case "pdf" -> extractPdf(fileBytes);

		case "docx" -> extractDocx(fileBytes);

		case "xlsx" -> extractXlsx(fileBytes);

		case "txt", "csv", "json" -> extractPlainText(fileBytes);

		case "png", "jpg", "jpeg" -> extractImageText(fileBytes);

		default -> throw new IllegalArgumentException("Unsupported document format: " + extension);
		};

		return normalizeText(extractedText);
	}

	private String extractPdf(byte[] fileBytes) throws IOException {

		try (PDDocument document = Loader.loadPDF(fileBytes)) {

			PDFTextStripper stripper = new PDFTextStripper();

			return stripper.getText(document);
		}
	}

	private String extractDocx(byte[] fileBytes) throws IOException {

		try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(fileBytes))) {

			try (XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

				return extractor.getText();
			}
		}
	}

	private String extractXlsx(byte[] fileBytes) throws IOException {

		StringBuilder extractedText = new StringBuilder();

		try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(fileBytes))) {

			DataFormatter formatter = new DataFormatter();

			FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

			for (Sheet sheet : workbook) {

				extractedText.append("Sheet: ").append(sheet.getSheetName()).append("\n");

				for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {

					Row row = sheet.getRow(rowIndex);

					if (row == null) {
						extractedText.append("\n");
						continue;
					}

					int firstCell = row.getFirstCellNum();

					int lastCell = row.getLastCellNum();

					if (firstCell < 0) {
						continue;
					}

					for (int cellIndex = firstCell; cellIndex < lastCell; cellIndex++) {

						Cell cell = row.getCell(cellIndex);

						if (cellIndex > firstCell) {
							extractedText.append("\t");
						}

						if (cell != null) {

							extractedText.append(formatter.formatCellValue(cell, evaluator));
						}
					}

					extractedText.append("\n");
				}

				extractedText.append("\n");
			}
		}

		return extractedText.toString();
	}

	private String extractPlainText(byte[] fileBytes) {

		return new String(fileBytes, StandardCharsets.UTF_8);
	}

	private String extractImageText(byte[] fileBytes) throws Exception {

		if (tessdataPath == null || tessdataPath.isBlank()) {

			throw new IllegalStateException(
					"TESSDATA_PATH is not configured. " + "Configure the Tesseract tessdata directory.");
		}

		Path tessdataDirectory = Path.of(tessdataPath).toAbsolutePath().normalize();

		if (!Files.isDirectory(tessdataDirectory)) {

			throw new IllegalStateException("Tesseract tessdata directory does not exist: " + tessdataDirectory);
		}

		BufferedImage image = ImageIO.read(new ByteArrayInputStream(fileBytes));

		if (image == null) {

			throw new IOException("Unable to read the uploaded image.");
		}

		Tesseract tesseract = new Tesseract();

		tesseract.setDatapath(tessdataDirectory.toString());

		tesseract.setLanguage(ocrLanguage);

		return tesseract.doOCR(image);
	}

	private String normalizeText(String text) {

		if (text == null) {
			return "";
		}

		return text.replace("\u0000", "").replace("\r\n", "\n").replace("\r", "\n").strip();
	}
}

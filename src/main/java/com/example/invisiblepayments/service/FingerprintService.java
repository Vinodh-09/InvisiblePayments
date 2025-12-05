package com.example.invisiblepayments.service;

import com.example.invisiblepayments.fingerprint.FingerprintException;
import com.machinezoo.sourceafis.FingerprintImage;
import com.machinezoo.sourceafis.FingerprintMatcher;
import com.machinezoo.sourceafis.FingerprintTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@Service
public class FingerprintService {
	
	private static final Logger log = LoggerFactory.getLogger(FingerprintService.class);
	private static final double MATCH_THRESHOLD = 40.0; 
	
	
	public byte[] extractTemplate(MultipartFile fingerprintImage) throws FingerprintException {
		try {
			log.debug("Extracting template from fingerprint image: {}", fingerprintImage.getOriginalFilename());
			byte[] imageBytes = fingerprintImage.getBytes();
			return extractTemplate(imageBytes);
		} catch (IOException e) {
			log.error("Failed to read fingerprint image", e);
			throw new FingerprintException("Failed to read fingerprint image: " + e.getMessage(), e);
		}
	}
	
		public byte[] extractTemplate(byte[] imageBytes) throws FingerprintException {
		try {
			log.debug("Extracting template from fingerprint image ({} bytes)", imageBytes.length);
			
			
			FingerprintImage image = new FingerprintImage()
					.dpi(500)
					.decode(imageBytes);
			
			
			FingerprintTemplate template = new FingerprintTemplate(image);
			
			
			byte[] templateBytes = template.toByteArray();
			
			log.info("Successfully extracted fingerprint template ({} bytes)", templateBytes.length);
			return templateBytes;
			
		} catch (Exception e) {
			log.error("Failed to extract fingerprint template", e);
			throw new FingerprintException("Failed to extract fingerprint template: " + e.getMessage(), e);
		}
	}
	
	public boolean matchTemplates(byte[] probeTemplate, byte[] candidateTemplate) {
		try {
			log.debug("Matching fingerprint templates");
			
			
			FingerprintTemplate probe = new FingerprintTemplate(probeTemplate);
			FingerprintTemplate candidate = new FingerprintTemplate(candidateTemplate);
			
			FingerprintMatcher matcher = new FingerprintMatcher(probe);
			double score = matcher.match(candidate);
			
			log.info("Fingerprint match score: {}", score);
			boolean isMatch = score >= MATCH_THRESHOLD;
			
			if (isMatch) {
				log.info("Fingerprint match successful (score: {})", score);
			} else {
				log.warn("Fingerprint match failed (score: {}, threshold: {})", score, MATCH_THRESHOLD);
			}
			
			return isMatch;
			
		} catch (Exception e) {
			log.error("Error during fingerprint matching", e);
			return false;
		}
	}
	
	
	public double findBestMatch(byte[] probeTemplate, byte[]... candidateTemplates) {
		try {
			FingerprintTemplate probe = new FingerprintTemplate(probeTemplate);
			FingerprintMatcher matcher = new FingerprintMatcher(probe);
			
			double bestScore = -1;
			for (byte[] candidateBytes : candidateTemplates) {
				FingerprintTemplate candidate = new FingerprintTemplate(candidateBytes);
				double score = matcher.match(candidate);
				if (score > bestScore) {
					bestScore = score;
				}
			}
			
			log.debug("Best match score: {}", bestScore);
			return bestScore;
			
		} catch (Exception e) {
			log.error("Error during fingerprint search", e);
			return -1;
		}
	}
}


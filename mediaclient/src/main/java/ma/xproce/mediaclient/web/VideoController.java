package ma.xproce.mediaclient.web;

import ma.xproce.mediaclient.dto.UploadVideoRequestDto;
import ma.xproce.mediaclient.dto.VideoDto;
import ma.xproce.mediaclient.service.VideoServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;

@RequestMapping("/api")
@RestController
public class VideoController {
	@Autowired
	private VideoServiceClient videoServiceClient;

	// Upload une vidéo avec les données fournie en JSON
	@PostMapping("/videos")
	public ResponseEntity<VideoDto> uploadVideo(@RequestBody UploadVideoRequestDto req) {
		// Basic validation to avoid passing nulls into protobuf builders
		if (req == null
				|| !StringUtils.hasText(req.getTitle())
				|| !StringUtils.hasText(req.getUrl())
				|| req.getCreator() == null
				|| !StringUtils.hasText(req.getCreator().getName())
				|| !StringUtils.hasText(req.getCreator().getEmail())) {
			System.err.println("Invalid upload request: missing required fields: " + req);
			return ResponseEntity.badRequest().build();
		}

		try {
			VideoDto videoDto = videoServiceClient.uploadVideo(req);
			System.out.println("Video uploaded: " + videoDto);
			return ResponseEntity.ok(videoDto);
		} catch (Exception ex) {
			System.err.println("Error uploading video: " + ex.getMessage());
			ex.printStackTrace();
			return ResponseEntity.status(500).build();
		}
	}

	// Récupère une vidéo par id
	@GetMapping("/videos/{id}")
	public ResponseEntity<VideoDto> getVideo(@PathVariable String id) {
		try {
			VideoDto videoDto = videoServiceClient.getVideo(id);
			if (videoDto == null) {
				return ResponseEntity.notFound().build();
			}
			System.out.println("Video retrieved: " + videoDto);
			return ResponseEntity.ok(videoDto);
		} catch (Exception ex) {
			System.err.println("Error retrieving video: " + ex.getMessage());
			return ResponseEntity.status(500).build();
		}
	}
}

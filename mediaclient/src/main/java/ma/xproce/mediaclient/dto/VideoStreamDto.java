package ma.xproce.mediaclient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class VideoStreamDto {
    private List<VideoDto> videos;

    @Override
    public String toString() {
        return "VideoStreamDto{" +
                "videos=" + videos +
                '}';
    }

    public List<VideoDto> getVideos() {
        return videos;
    }

    public VideoStreamDto(List<VideoDto> videos) {
        this.videos = videos;
    }
}

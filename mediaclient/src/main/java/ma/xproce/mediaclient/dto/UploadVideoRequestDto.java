package ma.xproce.mediaclient.dto;

public class UploadVideoRequestDto {
    private String title;
    private String description;
    private String url;
    private Integer durationSeconds;
    private CreatorDto creator;

    public UploadVideoRequestDto() {
    }

    public UploadVideoRequestDto(String title, String description, String url, Integer durationSeconds, CreatorDto creator) {
        this.title = title;
        this.description = description;
        this.url = url;
        this.durationSeconds = durationSeconds;
        this.creator = creator;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public CreatorDto getCreator() {
        return creator;
    }

    public void setCreator(CreatorDto creator) {
        this.creator = creator;
    }

    @Override
    public String toString() {
        return "UploadVideoRequestDto{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", url='" + url + '\'' +
                ", durationSeconds=" + durationSeconds +
                ", creator=" + creator +
                '}';
    }
}

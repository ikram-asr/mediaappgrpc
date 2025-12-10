package ma.xproce.mediaserver.dao.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity

@ToString
@Data
@AllArgsConstructor
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    private String name;
    private String url;
    private String description;
    @ManyToOne
    @JoinColumn(name = "creator_id")
    private Creator creator;
    public Video(String name, String url, String description, Creator creator) {
        this.name = name;
        this.url = url;
        this.description = description;
        this.creator = creator;


    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreator(Creator creator) {
        this.creator = creator;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public Creator getCreator() {
        return creator;
    }

    public Video() {
    }
}
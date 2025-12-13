package ma.xproce.mediaserver.dao.repositories;

import ma.xproce.mediaserver.dao.entities.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video,Integer> {
	// Find videos by their creator's id
	java.util.List<Video> findByCreator_Id(Integer creatorId);
}

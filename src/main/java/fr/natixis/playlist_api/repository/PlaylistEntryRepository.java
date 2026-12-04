package fr.natixis.playlist_api.repository;


import fr.natixis.playlist_api.domain.PlaylistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistEntryRepository extends JpaRepository<PlaylistEntry, Long> {

    boolean existsBySongId(Long songId);
}

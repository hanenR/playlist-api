package fr.natixis.playlist_api.repository;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SongRepository extends JpaRepository<Song, Long> {

    /**
     * Filtres optionnels. Un {@code genre} vide veut dire « tous les genres » ; {@code artistPattern}
     * est un motif LIKE en minuscules (« % » veut dire « tous les artistes »). Les paramètres ne
     * sont jamais null volontairement : ça évite des soucis d'inférence de type avec les
     * paramètres null sur certaines bases de données.
     */
    @Query("""
            select s from Song s
            where (:genre = '' or lower(s.genre) = :genre)
              and lower(s.artist) like :artistPattern
            """)
    Page<Song> search(@Param("genre") String genre,
                      @Param("artistPattern") String artistPattern,
                      Pageable pageable);
}

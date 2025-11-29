package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Ranking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RankingMapper {
    List<Ranking> findTopUsers(@Param("limit") int limit);
    Long countReservationsByUserId(String userId);
}


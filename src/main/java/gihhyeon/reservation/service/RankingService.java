package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Ranking;
import gihhyeon.reservation.repository.RankingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final RankingMapper rankingMapper;

    public List<Ranking> getTopUsers(int limit) {
        return rankingMapper.findTopUsers(limit);
    }

    public Long getReservationCountByUserId(String userId) {
        return rankingMapper.countReservationsByUserId(userId);
    }
}






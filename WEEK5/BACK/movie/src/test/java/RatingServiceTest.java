package com.umc.movie.service;

import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.entity.Member;
import com.umc.movie.entity.Rating;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    @DisplayName("같은 영화에 평점을 중복 등록하면 RATING409_1 예외를 던진다")
    void createRatingWhenDuplicated() {

        Member member = Member.builder()
                .email("rating@umc.com")
                .password("암호화된비밀번호")
                .nickname("평점테스터")
                .build();

        given(memberRepository.findById(1L))
                .willReturn(Optional.of(member));

        given(ratingRepository.existsByMember_MemberIdAndMovieId(1L, 550L))
                .willReturn(true);

        CreateRatingRequest request =
                new CreateRatingRequest(550L, 5, "재미있는 영화");

        assertThatThrownBy(() -> ratingService.create(1L, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("이미 이 영화에 평점을 남기셨습니다.")
                .hasFieldOrPropertyWithValue("code", "RATING409_1");

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("다른 회원의 평점을 수정하면 RATING403_1 예외를 던진다")
    void updateRatingWhenNotOwner() {

        Member owner = mock(Member.class);

        given(owner.getMemberId()).willReturn(2L);

        Rating rating = Rating.builder()
                .member(owner)
                .movieId(550L)
                .score(5)
                .comment("기존 후기")
                .build();

        given(ratingRepository.findById(1L))
                .willReturn(Optional.of(rating));

        UpdateRatingRequest request =
                new UpdateRatingRequest(3, "수정된 후기");

        assertThatThrownBy(() -> ratingService.update(1L, 1L, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("본인이 작성한 평점만 수정하거나 삭제할 수 있습니다.")
                .hasFieldOrPropertyWithValue("code", "RATING403_1");

        verify(ratingRepository, never()).save(any(Rating.class));
    }
}
package com.example.Web_Social.Service.User;

import com.example.Web_Social.DTO.Users.InterestDTO;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.CommentRepository;
import com.example.Web_Social.Repository.ReactRepository;
import com.example.Web_Social.Repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserInterestService {
    @Autowired
    private ReactRepository reactRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UsersRepository usersRepository;

    // Phân tích sở thích từ lịch sử tương tác
    public Set<String> analyzeUserInterests(Long userId) {
        Set<String> interests = new HashSet<>();

        // Lấy chủ đề từ các bài viết đã like
        List<String> likedSubjects = reactRepository.findSubjectsByUserId(userId);
        interests.addAll(likedSubjects);

        // Lấy chủ đề từ các bài viết đã comment
        List<String> commentedSubjects = commentRepository.findSubjectsByUserId(userId);
        interests.addAll(commentedSubjects);

        return interests;
    }

    public List<InterestDTO> getUserInterests(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return user.getInterests().stream()
                .map(interest -> {
                    InterestDTO dto = new InterestDTO();
                    dto.setId(interest.getId());
                    dto.setSubject(interest.getSubject());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}

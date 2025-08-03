package com.example.Web_Social.Service.User;

import com.example.Web_Social.DTO.Users.responseUserDTO;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsersService {

    @Autowired
    private UsersRepository usersRepository;

    public List<Users> getAllUsers() {
        return usersRepository.findAll();
    }

    public Optional<responseUserDTO> getUserById(Long id) {
        return usersRepository.findById(id).map(user ->
                new responseUserDTO(user.getUserID(), user.getUserFirstName(), user.getUserLastName(), user.getUserDateOfBirth(), user.getUserGender(), user.getUserAddress(), user.getUserSchool(),user.getUserRelationshipStatus(),user.getUserImageAvatar(),user.getUserCreateAt(), user.getUserDesc(), user.getIsDoBHidden(),user.getIsSchoolHidden(),user.getIsRelationshipHidden())
        );
    }

    public Users createUser(Users user) {
        user.setUserCreateAt(LocalDateTime.now());
        return usersRepository.save(user);
    }

    public Page<responseUserDTO> searchUsersByName(String query, Pageable pageable) {
        Page<Users> usersPage = usersRepository.searchUsersByName(query, pageable);
        return usersPage.map(user -> new responseUserDTO(
                user.getUserID(),
                user.getUserFirstName(),
                user.getUserLastName(),
                user.getUserDateOfBirth(),
                user.getUserGender(),
                user.getUserAddress(),
                user.getUserSchool(),
                user.getUserRelationshipStatus(),
                user.getUserImageAvatar(),
                user.getUserCreateAt(),
                user.getUserDesc(),
                user.getIsDoBHidden(),
                user.getIsSchoolHidden(),
                user.getIsRelationshipHidden()
        ));
    }

    public Users updateUser(Long id, Users updatedUser) {
        return usersRepository.findById(id).map(user -> {
            user.setUserFirstName(updatedUser.getUserFirstName());
            user.setUserLastName(updatedUser.getUserLastName());
            user.setUserDateOfBirth(updatedUser.getUserDateOfBirth());
            user.setUserGender(updatedUser.getUserGender());
            user.setUserAddress(updatedUser.getUserAddress());
            user.setUserSchool(updatedUser.getUserSchool());
            user.setUserRelationshipStatus(updatedUser.getUserRelationshipStatus());
            user.setUserImageAvatar(updatedUser.getUserImageAvatar());
            user.setUserImageCover(updatedUser.getUserImageCover());
            user.setIsDoBHidden(updatedUser.getIsDoBHidden());
            user.setIsSchoolHidden(updatedUser.getIsSchoolHidden());
            user.setIsRelationshipHidden(updatedUser.getIsRelationshipHidden());
            user.setUserDesc(updatedUser.getUserDesc());
            return usersRepository.save(user);
        }).orElse(null);
    }

    public void deleteUser(Long id) {
        usersRepository.deleteById(id);
    }
}

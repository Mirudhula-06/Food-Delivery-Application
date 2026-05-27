package com.example.userservice.service;

import com.example.userservice.dto.UserRegistrationRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.entity.User;
import com.example.userservice.exception.DataNotFoundException;
import com.example.userservice.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements IUserService{

    @Autowired
    private IUserRepository userRepository;

    @Override
    public UserResponse getUserById(Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if(optionalUser.isPresent()){
            User user = optionalUser.get();
            UserResponse userResponse=new UserResponse();

            return mapToResponse(user);
        }
        else{
            throw new DataNotFoundException("user not found with ID: "+userId);
        }

    }

    @Override
    public UserResponse registerUser(UserRegistrationRequest request) {
        User userEntity  = new User();
        userEntity.setName(request.getName());
        userEntity.setEmail(request.getEmail());
        userEntity.setPhone(request.getPhone());

        User user = userRepository.save(userEntity);

//        UserResponse userResponse=new UserResponse();
//        userResponse.setId(user.getId());
//        userResponse.setName(user.getName());
//        userResponse.setEmail(user.getEmail());
//        userResponse.setPhone(user.getPhone());
//        return userResponse;
        return mapToResponse(user);
    }
    private UserResponse mapToResponse(User user){
        UserResponse response=new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        return response;
    }
}

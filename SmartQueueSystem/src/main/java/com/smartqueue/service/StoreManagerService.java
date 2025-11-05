package com.smartqueue.service;

import com.smartqueue.model.StoreManager;
import com.smartqueue.repository.StoreManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class StoreManagerService {

    @Autowired
    private StoreManagerRepository repository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    public StoreManager register(StoreManager manager) {
        manager.setPassword(encoder.encode(manager.getPassword()));
        return repository.save(manager);
    }

    public Optional<StoreManager> login(String email, String password) {
        Optional<StoreManager> opt = repository.findByEmail(email);
        if (opt.isPresent() && encoder.matches(password, opt.get().getPassword())) {
            return opt;
        }
        return Optional.empty();
    }
}

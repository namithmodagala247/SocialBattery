
package SocialBattery.service;

import SocialBattery.dto.RegisterRequest;
import SocialBattery.dto.ForgotPasswordRequest;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;
import SocialBattery.dto.UpdateProfileRequest;
import SocialBattery.dto.ChangePasswordRequest;
import SocialBattery.dto.DeleteAccountRequest;

import SocialBattery.entity.User;
import SocialBattery.entity.UserSecurityAnswer;
import SocialBattery.entity.SecurityQuestion;

import SocialBattery.repository.UserRepository;
import SocialBattery.repository.UserSecurityAnswerRepository;
import SocialBattery.repository.SecurityQuestionRepository;
import SocialBattery.repository.BatteryRepository;
import SocialBattery.repository.InteractionRepository;
import SocialBattery.repository.BatteryHistoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSecurityAnswerRepository answerRepository;
    private final SecurityQuestionRepository questionRepository;
    private final BatteryRepository batteryRepository;
    private final InteractionRepository interactionRepository;
    private final BatteryHistoryRepository batteryHistoryRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            UserSecurityAnswerRepository answerRepository,
            SecurityQuestionRepository questionRepository,
            BatteryRepository batteryRepository,
            InteractionRepository interactionRepository,
            BatteryHistoryRepository batteryHistoryRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.batteryRepository = batteryRepository;
        this.interactionRepository = interactionRepository;
        this.batteryHistoryRepository = batteryHistoryRepository;
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email cannot be empty");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeAnswer(String answer) {

        if (answer == null || answer.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Security answer cannot be empty");
        }

        return answer.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    private User findUser(String email) {

        String normalizedEmail = normalizeEmail(email);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    private SecurityQuestion findQuestion(Long questionId) {

        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid security question selected"));
    }

    // USER REGISTRATION

    @Transactional
    public User register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered");
        }

        if (request.getSecurityAnswers() == null
                || request.getSecurityAnswers().size() != 3) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select exactly 3 security questions");
        }

        Set<Long> questionIds = new HashSet<>();

        for (RegisterRequest.SecurityAnswerRequest answer : request.getSecurityAnswers()) {

            if (answer.getQuestionId() == null
                    || answer.getAnswer() == null
                    || answer.getAnswer().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "All security questions need answers");
            }

            if (!questionIds.add(answer.getQuestionId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please select 3 different questions");
            }

            if (!questionRepository.existsById(answer.getQuestionId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid security question selected");
            }
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        for (RegisterRequest.SecurityAnswerRequest answer : request.getSecurityAnswers()) {

            SecurityQuestion question = findQuestion(answer.getQuestionId());

            UserSecurityAnswer securityAnswer = new UserSecurityAnswer();

            securityAnswer.setUser(savedUser);
            securityAnswer.setQuestion(question);
            securityAnswer.setAnswerHash(
                    passwordEncoder.encode(
                            normalizeAnswer(answer.getAnswer())));

            answerRepository.save(securityAnswer);
        }

        return savedUser;
    }

    // USER LOGIN

    public User login(String email, String password) {

        String normalizedEmail = normalizeEmail(email);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        if (password == null
                || !passwordEncoder.matches(
                        password, user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        return user;
    }

    // GET RECOVERY QUESTIONS

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRecoveryQuestions(
            String email) {

        String normalizedEmail = normalizeEmail(email);

        List<UserSecurityAnswer> answers = answerRepository.findByUser_Email(normalizedEmail);

        if (answers == null || answers.size() != 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to retrieve recovery questions");
        }

        return answers.stream()
                .map(answer -> Map.<String, Object>of(
                        "questionId",
                        answer.getQuestion().getId(),
                        "question",
                        answer.getQuestion().getQuestion()))
                .toList();
    }

    // RESET PASSWORD

    @Transactional
    public void resetPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(
                normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid recovery details"));

        List<UserSecurityAnswer> storedAnswers = answerRepository.findByUser(user);

        if (request.getSecurityAnswers() == null
                || request.getSecurityAnswers().size() != 3
                || storedAnswers == null
                || storedAnswers.size() != 3) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid recovery details");
        }

        Map<Long, String> submittedAnswers = new HashMap<>();

        for (ForgotPasswordRequest.SecurityAnswer answer : request.getSecurityAnswers()) {

            if (answer.getQuestionId() == null
                    || answer.getAnswer() == null
                    || answer.getAnswer().isBlank()
                    || submittedAnswers.put(
                            answer.getQuestionId(),
                            answer.getAnswer()) != null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid recovery details");
            }
        }

        for (UserSecurityAnswer stored : storedAnswers) {

            String submitted = submittedAnswers.get(
                    stored.getQuestion().getId());

            if (submitted == null
                    || !passwordEncoder.matches(
                            normalizeAnswer(submitted),
                            stored.getAnswerHash())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid recovery details");
            }
        }

        if (request.getNewPassword() == null
                || request.getNewPassword().length() < 8
                || request.getNewPassword().length() > 128) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must contain between 8 and 128 characters");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }

    // CHANGE SECURITY QUESTIONS

    @Transactional
    public void changeSecurityQuestions(
            String email,
            ChangeSecurityQuestionsRequest request) {

        User user = findUser(email);

        if (request.getCurrentPassword() == null
                || !passwordEncoder.matches(
                        request.getCurrentPassword(),
                        user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        if (request.getSecurityAnswers() == null
                || request.getSecurityAnswers().size() != 3) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select exactly 3 questions");
        }

        Set<Long> questionIds = new HashSet<>();

        for (ChangeSecurityQuestionsRequest.SecurityAnswer answer : request.getSecurityAnswers()) {

            if (answer.getQuestionId() == null
                    || answer.getAnswer() == null
                    || answer.getAnswer().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "All questions need answers");
            }

            if (!questionIds.add(answer.getQuestionId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please select 3 different questions");
            }

            if (!questionRepository.existsById(
                    answer.getQuestionId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid security question");
            }
        }

        answerRepository.deleteByUser(user);

        for (ChangeSecurityQuestionsRequest.SecurityAnswer answer : request.getSecurityAnswers()) {

            SecurityQuestion question = findQuestion(answer.getQuestionId());

            UserSecurityAnswer securityAnswer = new UserSecurityAnswer();

            securityAnswer.setUser(user);
            securityAnswer.setQuestion(question);
            securityAnswer.setAnswerHash(
                    passwordEncoder.encode(
                            normalizeAnswer(answer.getAnswer())));

            answerRepository.save(securityAnswer);
        }
    }

    // GET USER PROFILE

    @Transactional(readOnly = true)
    public Map<String, Object> getUserProfile(String email) {

        User user = findUser(email);

        return Map.of(
                "userId", user.getId(),
                "name", user.getName(),
                "email", user.getEmail());
    }

    // UPDATE PROFILE

    @Transactional
    public User updateProfile(
            String currentEmail,
            UpdateProfileRequest request) {

        User user = findUser(currentEmail);

        if (request.getName() == null
                || request.getName().isBlank()
                || request.getEmail() == null
                || request.getEmail().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name and email cannot be empty");
        }

        String newEmail = normalizeEmail(request.getEmail());

        if (!user.getEmail().equalsIgnoreCase(newEmail)
                && userRepository.existsByEmail(newEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered");
        }

        user.setName(request.getName().trim());
        user.setEmail(newEmail);

        return userRepository.save(user);
    }

    // CHANGE PASSWORD

    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        User user = findUser(email);

        if (request.getCurrentPassword() == null
                || !passwordEncoder.matches(
                        request.getCurrentPassword(),
                        user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        if (request.getNewPassword() == null
                || request.getNewPassword().length() < 8
                || request.getNewPassword().length() > 128) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must contain between 8 and 128 characters");
        }

        if (request.getConfirmPassword() == null
                || !request.getNewPassword().equals(
                        request.getConfirmPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password and confirm password do not match");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }

    // DELETE ACCOUNT

    @Transactional
    public void deleteAccount(
            String email,
            DeleteAccountRequest request) {

        User user = findUser(email);

        if (request.getCurrentPassword() == null
                || !passwordEncoder.matches(
                        request.getCurrentPassword(),
                        user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        Long userId = user.getId();

        interactionRepository.deleteByUser_Id(userId);
        batteryHistoryRepository.deleteByUser_Id(userId);
        batteryRepository.deleteByUser_Id(userId);
        answerRepository.deleteByUser(user);

        userRepository.delete(user);
    }
}

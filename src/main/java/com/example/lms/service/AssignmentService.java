package com.example.lms.service;

import com.example.lms.dto.AssignmentDtos.*;
import com.example.lms.entity.Assignment;
import com.example.lms.entity.Lesson;
import com.example.lms.entity.Submission;
import com.example.lms.entity.SubmissionStatus;
import com.example.lms.entity.User;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.AssignmentRepository;
import com.example.lms.repository.LessonRepository;
import com.example.lms.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;
    private final Lookup lookup;

    @Transactional
    public AssignmentView create(Long lessonId, AssignmentRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new NotFoundException("Lesson", lessonId));
        Assignment assignment = new Assignment();
        apply(assignment, request);
        lesson.addAssignment(assignment);
        assignmentRepository.save(assignment);
        log.info("Assignment created: id={}, lesson={}", assignment.getId(), lessonId);
        return toView(assignment);
    }

    public AssignmentView get(Long id) {
        return toView(find(id));
    }

    @Transactional
    public AssignmentView update(Long id, AssignmentRequest request) {
        Assignment assignment = find(id);
        apply(assignment, request);
        return toView(assignment);
    }

    /** Решения удаляются каскадом. */
    @Transactional
    public void delete(Long id) {
        assignmentRepository.delete(find(id));
    }

    @Transactional
    public SubmissionView submit(Long assignmentId, SubmitRequest request) {
        Assignment assignment = find(assignmentId);
        User student = lookup.student(request.studentId());
        lookup.requireEnrolled(student.getId(), assignment.getLesson().getModule().getCourse().getId());

        if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) {
            throw new ConflictException("Student " + student.getId() + " already submitted assignment " + assignmentId);
        }
        LocalDateTime now = LocalDateTime.now();
        if (assignment.getDueDate() != null && now.isAfter(assignment.getDueDate())) {
            throw new BusinessException("Deadline for assignment " + assignmentId + " has passed");
        }
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(request.content());
        submission.setSubmittedAt(now);
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submissionRepository.save(submission);
        log.info("Submission created: id={}, assignment={}, student={}", submission.getId(), assignmentId, student.getId());
        return toView(submission);
    }

    @Transactional
    public SubmissionView grade(Long submissionId, GradeRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new NotFoundException("Submission", submissionId));
        Integer max = submission.getAssignment().getMaxScore();
        if (request.score() > max) {
            throw new BusinessException("Score " + request.score() + " exceeds max score " + max);
        }
        submission.setScore(request.score());
        submission.setFeedback(request.feedback());
        submission.setStatus(SubmissionStatus.GRADED);
        log.info("Submission graded: id={}, score={}", submissionId, request.score());
        return toView(submission);
    }

    public List<SubmissionView> submissionsOfAssignment(Long assignmentId) {
        find(assignmentId);
        return submissionRepository.findByAssignmentId(assignmentId).stream().map(this::toView).toList();
    }

    public List<SubmissionView> submissionsOfStudent(Long studentId) {
        lookup.user(studentId);
        return submissionRepository.findByStudentId(studentId).stream().map(this::toView).toList();
    }

    private Assignment find(Long id) {
        return assignmentRepository.findById(id).orElseThrow(() -> new NotFoundException("Assignment", id));
    }

    private void apply(Assignment a, AssignmentRequest r) {
        a.setTitle(r.title().trim());
        a.setDescription(r.description());
        a.setDueDate(r.dueDate());
        a.setMaxScore(r.maxScore());
    }

    private AssignmentView toView(Assignment a) {
        return new AssignmentView(a.getId(), a.getLesson().getId(), a.getTitle(), a.getDescription(),
                a.getDueDate(), a.getMaxScore());
    }

    private SubmissionView toView(Submission s) {
        return new SubmissionView(s.getId(), s.getAssignment().getId(), s.getAssignment().getTitle(),
                s.getStudent().getId(), s.getStudent().getName(), s.getSubmittedAt(), s.getContent(),
                s.getScore(), s.getFeedback(), s.getStatus());
    }
}

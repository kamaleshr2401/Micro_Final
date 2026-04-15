package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.dto.request.*;

import com.urbanissue.tracker.dto.response.IssueResponse;

import com.urbanissue.tracker.entity.*;

import com.urbanissue.tracker.enums.*;

import com.urbanissue.tracker.exception.*;

import com.urbanissue.tracker.repository.*;

import com.urbanissue.tracker.service.EmailService;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

import java.util.List;

import java.util.stream.Collectors;
 
@Service

@Transactional

public class IssueServiceImpl {
 
    private final IssueRepository issueRepository;

    private final UserRepository userRepository;

    private final CategoryRepository categoryRepository;

    private final IssueStatusHistoryRepository historyRepository;

    private final NotificationServiceImpl notificationService;

    private final EmailService emailService;

    private final FileStorageServiceImpl fileStorage;
 
    public IssueServiceImpl(IssueRepository issueRepository,

                             UserRepository userRepository,

                             CategoryRepository categoryRepository,

                             IssueStatusHistoryRepository historyRepository,

                             NotificationServiceImpl notificationService,

                             EmailService emailService,

                             FileStorageServiceImpl fileStorage) {

        this.issueRepository     = issueRepository;

        this.userRepository      = userRepository;

        this.categoryRepository  = categoryRepository;

        this.historyRepository   = historyRepository;

        this.notificationService = notificationService;

        this.emailService        = emailService;

        this.fileStorage         = fileStorage;

    }
 
    // ══════════════════════════════════════════════════════════════

    //  CITIZEN

    // ══════════════════════════════════════════════════════════════
 
    public IssueResponse createIssue(CreateIssueRequest req,

                                      List<MultipartFile> photos,

                                      Long citizenId) {

        User citizen = userRepository.findById(citizenId)

            .orElseThrow(() -> new ResourceNotFoundException("Citizen not found"));

        Category category = categoryRepository.findById(req.getCategoryId())

            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
 
        Issue issue = Issue.builder()

            .title(req.getTitle())

            .description(req.getDescription())

            .category(category)

            .latitude(req.getLatitude())

            .longitude(req.getLongitude())

            .address(req.getAddress())

            .ward(citizen.getWard())

            .citizen(citizen)

            .status(IssueStatus.REPORTED)

            .build();

        Issue saved = issueRepository.save(issue);
 
        if (photos != null && !photos.isEmpty()) {

            for (MultipartFile photo : photos) {

                String url = fileStorage.storeFile(photo);

                IssuePhoto p = IssuePhoto.builder()

                    .issue(saved).photoUrl(url).photoType(PhotoType.REPORT).build();

                saved.getPhotos().add(p);

            }

            issueRepository.save(saved);

        }
 
        addHistory(saved, null, IssueStatus.REPORTED.name(), citizen, "Issue reported by citizen");

        return toResponse(saved);

    }
 
    public IssueResponse addPhoto(Long issueId, MultipartFile file,

                                   String photoType, Long userId) {

        Issue issue = getIssueOrThrow(issueId);

        String url = fileStorage.storeFile(file);

        IssuePhoto p = IssuePhoto.builder()

            .issue(issue).photoUrl(url)

            .photoType(PhotoType.valueOf(photoType.toUpperCase()))

            .build();

        issue.getPhotos().add(p);

        issueRepository.save(issue);

        return toResponse(issue);

    }
 
    public IssueResponse addResolutionPhotos(Long issueId,

                                              List<MultipartFile> photos,

                                              Long engineerId) {

        Issue issue = getIssueOrThrow(issueId);

        if (issue.getEngineer() == null ||

            !issue.getEngineer().getId().equals(engineerId)) {

            throw new UnauthorizedException("You are not assigned to this issue");

        }

        for (MultipartFile photo : photos) {

            String url = fileStorage.storeFile(photo);

            IssuePhoto p = IssuePhoto.builder()

                .issue(issue).photoUrl(url).photoType(PhotoType.RESOLUTION).build();

            issue.getPhotos().add(p);

        }

        issueRepository.save(issue);

        return toResponse(issue);

    }
 
    public List<IssueResponse> getMyCitizenIssues(Long citizenId) {

        return issueRepository.findByCitizenId(citizenId)

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    // ══════════════════════════════════════════════════════════════

    //  ENGINEER

    // ══════════════════════════════════════════════════════════════
 
    public List<IssueResponse> getMyEngineerIssues(Long engineerId) {

        return issueRepository.findByEngineerId(engineerId)

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    public IssueResponse updateStatus(Long issueId,

                                       UpdateStatusRequest req,

                                       Long userId) {

        Issue issue = getIssueOrThrow(issueId);

        IssueStatus newStatus = req.getStatus();
 
        if (newStatus == IssueStatus.IN_PROGRESS || newStatus == IssueStatus.RESOLVED) {

            if (issue.getEngineer() == null ||

                !issue.getEngineer().getId().equals(userId)) {

                throw new UnauthorizedException("You are not assigned to this issue");

            }

        }
 
        User changedBy = userRepository.findById(userId)

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
 
        String prevStatus = issue.getStatus().name();

        issue.setStatus(newStatus);

        if (newStatus == IssueStatus.CLOSED || newStatus == IssueStatus.RESOLVED) {

            issue.setClosedAt(LocalDateTime.now());

        }

        issueRepository.save(issue);

        addHistory(issue, prevStatus, newStatus.name(), changedBy, req.getRemarks());
 
        emailService.sendStatusUpdate(

            issue.getCitizen().getEmail(), issue.getCitizen().getName(),

            issueId, newStatus.name(), issue.getCategory().getName());

        notificationService.createNotification(

            issue.getCitizen().getId(),

            "Your issue #" + issueId + " status updated to " + newStatus.name(),

            issueId);
 
        return toResponse(issue);

    }
 
    // ❌ escalateIssue() method REMOVED
 
    public IssueResponse sendBackIssue(Long issueId,

                                        UpdateStatusRequest req,

                                        Long municipalityUserId) {

        Issue issue = getIssueOrThrow(issueId);

        User municipalityUser = userRepository.findById(municipalityUserId)

            .orElseThrow(() -> new ResourceNotFoundException("Municipality user not found"));
 
        String prevStatus = issue.getStatus().name();

        issue.setStatus(IssueStatus.SENT_BACK);

        issueRepository.save(issue);

        addHistory(issue, prevStatus, IssueStatus.SENT_BACK.name(),

            municipalityUser, req.getRemarks());
 
        if (issue.getEngineer() != null) {

            emailService.sendSendBackNotification(

                issue.getEngineer().getEmail(),

                issue.getEngineer().getName(),

                issueId, req.getRemarks());

            notificationService.createNotification(

                issue.getEngineer().getId(),

                "Issue #" + issueId + " sent back for rework", issueId);

        }

        return toResponse(issue);

    }
 
    // ══════════════════════════════════════════════════════════════

    //  MUNICIPALITY

    // ══════════════════════════════════════════════════════════════
 
    public IssueResponse assignIssue(Long issueId,

                                      AssignIssueRequest req,

                                      Long municipalityUserId) {

        Issue issue = getIssueOrThrow(issueId);

        User municipalityUser = userRepository.findById(municipalityUserId)

            .orElseThrow(() -> new ResourceNotFoundException("Municipality user not found"));

        User engineer = userRepository.findById(req.getEngineerId())

            .orElseThrow(() -> new ResourceNotFoundException("Engineer not found"));
 
        if (engineer.getRole() != Role.ENGINEER)

            throw new BadRequestException("Selected user is not an engineer");
 
        String prevStatus = issue.getStatus().name();

        issue.setEngineer(engineer);

        issue.setStatus(IssueStatus.ASSIGNED);

        issueRepository.save(issue);

        addHistory(issue, prevStatus, IssueStatus.ASSIGNED.name(),

            municipalityUser, "Assigned to engineer: " + engineer.getName());
 
        emailService.sendAssignmentNotification(

            engineer.getEmail(), engineer.getName(),

            issue.getId(), issue.getCategory().getName(), issue.getAddress());

        notificationService.createNotification(

            engineer.getId(),

            "Issue #" + issueId + " has been assigned to you", issueId);
 
        return toResponse(issue);

    }
 
    public List<IssueResponse> getIssuesByMunicipality(Long municipalityUserId) {

        User municipality = userRepository.findById(municipalityUserId)

            .orElseThrow(() -> new ResourceNotFoundException("Municipality user not found"));

        if (municipality.getWard() == null) return List.of();

        return issueRepository.findByWardId(municipality.getWard().getId())

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    public List<IssueResponse> getIssuesByWard(Long wardId) {

        return issueRepository.findByWardId(wardId)

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    // ══════════════════════════════════════════════════════════════

    //  SHARED

    // ══════════════════════════════════════════════════════════════
 
    public IssueResponse getIssueById(Long issueId) {

        return toResponse(getIssueOrThrow(issueId));

    }
 
    public List<IssueResponse> getAllIssues() {

        return issueRepository.findAll()

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    public List<IssueStatusHistory> getIssueHistory(Long issueId) {

        getIssueOrThrow(issueId);

        return historyRepository.findByIssueIdOrderByChangedAtAsc(issueId);

    }
 
    public List<IssueResponse> getMapIssues(Long wardId) {

        return issueRepository.findForMap(wardId)

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    // ══════════════════════════════════════════════════════════════

    //  PRIVATE HELPERS

    // ══════════════════════════════════════════════════════════════
 
    private Issue getIssueOrThrow(Long id) {

        return issueRepository.findById(id)

            .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

    }
 
    private void addHistory(Issue issue, String prevStatus,

                             String newStatus, User changedBy, String remarks) {

        IssueStatusHistory history = IssueStatusHistory.builder()

            .issue(issue)

            .previousStatus(prevStatus)

            .newStatus(newStatus)

            .changedBy(changedBy)

            .remarks(remarks)

            .build();

        historyRepository.save(history);

    }
 
    private IssueResponse toResponse(Issue i) {

        IssueResponse r = new IssueResponse();

        r.setId(i.getId());

        r.setTitle(i.getTitle());

        r.setDescription(i.getDescription());

        r.setStatus(i.getStatus().name());

        r.setLatitude(i.getLatitude());

        r.setLongitude(i.getLongitude());

        r.setAddress(i.getAddress());

        r.setCreatedAt(i.getCreatedAt());

        r.setClosedAt(i.getClosedAt());

        if (i.getCategory() != null) r.setCategoryName(i.getCategory().getName());

        if (i.getWard()     != null) r.setWardName(i.getWard().getName());

        if (i.getCitizen()  != null) r.setCitizenName(i.getCitizen().getName());

        if (i.getEngineer() != null) r.setEngineerName(i.getEngineer().getName());
 
        r.setPhotoUrls(i.getPhotos().stream()

            .map(IssuePhoto::getPhotoUrl)

            .collect(Collectors.toList()));
 
        r.setReportPhotoUrls(i.getPhotos().stream()

            .filter(p -> p.getPhotoType() == PhotoType.REPORT)

            .map(IssuePhoto::getPhotoUrl)

            .collect(Collectors.toList()));
 
        r.setResolutionPhotoUrls(i.getPhotos().stream()

            .filter(p -> p.getPhotoType() == PhotoType.RESOLUTION)

            .map(IssuePhoto::getPhotoUrl)

            .collect(Collectors.toList()));
 
        return r;

    }

}
 
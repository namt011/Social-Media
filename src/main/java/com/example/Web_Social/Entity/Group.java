package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "`groups`")
@Getter
@Setter
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupID;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column
    private String coverImg;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private Users owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GroupPrivacy privacy = GroupPrivacy.PUBLIC;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupMember> members = new ArrayList<>();

    @Column(name = "is_banned")
    private Boolean isBanned = false;

    @Column(name = "suspended_until")
    private LocalDateTime suspendedUntil;

    @Column(name = "member_count")
    private Long memberCount;

    @Column(name = "report_count")
    private Long reportCount;

    public enum GroupPrivacy {
        PUBLIC, PRIVATE
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    private List<Posts> posts = new ArrayList<>();

    // Thêm phương thức tiện ích
    public void addMember(GroupMember member) {
        members.add(member);
        member.setGroup(this);
    }

    public void removeMember(GroupMember member) {
        members.remove(member);
        member.setGroup(null);
    }
}
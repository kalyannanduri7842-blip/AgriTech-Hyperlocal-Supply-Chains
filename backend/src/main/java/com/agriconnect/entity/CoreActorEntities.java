package com.agriconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

public final class CoreActorEntities {
    private CoreActorEntities() {}

    @Entity @Table(name = "roles")
    public static class RoleEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(nullable = false, unique = true, length = 50) private String name;
        @Column(nullable = false, length = 255) private String description;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    @Entity @Table(name = "users")
    public static class UserEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "full_name", nullable = false, length = 120) private String fullName;
        @Column(nullable = false, unique = true, length = 160) private String email;
        @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
        @Column(length = 30) private String phone;
        @Column(nullable = false) private Boolean active = true;
        @Column(name = "email_verified", nullable = false) private Boolean emailVerified = true;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @ManyToMany(fetch = FetchType.EAGER)
        @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
        private Set<RoleEntity> roles = new HashSet<>();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPasswordHash() { return passwordHash; }
        public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        public Boolean getEmailVerified() { return emailVerified; }
        public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public Set<RoleEntity> getRoles() { return roles; }
        public void setRoles(Set<RoleEntity> roles) { this.roles = roles; }
    }

    @Entity @Table(name = "farmer_profiles")
    public static class FarmerProfileEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "user_id", nullable = false, unique = true) private Long userId;
        @Column(name = "farm_business_name", nullable = false, length = 140) private String farmBusinessName;
        @Column(name = "farm_size_acres", nullable = false) private Double farmSizeAcres = 5.0;
        @Column(name = "farming_practices", length = 255) private String farmingPractices;
        @Column(name = "verified_status", nullable = false, length = 30) private String verifiedStatus = "PENDING";
        @Column(name = "rating_avg", nullable = false) private Double ratingAvg = 4.8;
        @Column(name = "payout_account_mask", length = 40) private String payoutAccountMask;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getFarmBusinessName() { return farmBusinessName; }
        public void setFarmBusinessName(String farmBusinessName) { this.farmBusinessName = farmBusinessName; }
        public Double getFarmSizeAcres() { return farmSizeAcres; }
        public void setFarmSizeAcres(Double farmSizeAcres) { this.farmSizeAcres = farmSizeAcres; }
        public String getFarmingPractices() { return farmingPractices; }
        public void setFarmingPractices(String farmingPractices) { this.farmingPractices = farmingPractices; }
        public String getVerifiedStatus() { return verifiedStatus; }
        public void setVerifiedStatus(String verifiedStatus) { this.verifiedStatus = verifiedStatus; }
        public Double getRatingAvg() { return ratingAvg; }
        public void setRatingAvg(Double ratingAvg) { this.ratingAvg = ratingAvg; }
        public String getPayoutAccountMask() { return payoutAccountMask; }
        public void setPayoutAccountMask(String payoutAccountMask) { this.payoutAccountMask = payoutAccountMask; }
    }

    @Entity @Table(name = "delivery_partners")
    public static class DeliveryPartnerEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "user_id", nullable = false, unique = true) private Long userId;
        @Column(name = "vehicle_type", nullable = false, length = 60) private String vehicleType;
        @Column(name = "vehicle_number", nullable = false, length = 40) private String vehicleNumber;
        @Column(nullable = false) private Boolean verified = true;
        @Column(nullable = false) private Boolean available = true;
        @Column(name = "total_earnings", nullable = false, precision = 12, scale = 2) private BigDecimal totalEarnings = BigDecimal.ZERO;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getVehicleType() { return vehicleType; }
        public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
        public String getVehicleNumber() { return vehicleNumber; }
        public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
        public Boolean getVerified() { return verified; }
        public void setVerified(Boolean verified) { this.verified = verified; }
        public Boolean getAvailable() { return available; }
        public void setAvailable(Boolean available) { this.available = available; }
        public BigDecimal getTotalEarnings() { return totalEarnings; }
        public void setTotalEarnings(BigDecimal totalEarnings) { this.totalEarnings = totalEarnings; }
    }

    @Entity @Table(name = "farms")
    public static class FarmEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "farmer_user_id", nullable = false) private Long farmerUserId;
        @Column(name = "farm_name", nullable = false, length = 140) private String farmName;
        @Column(nullable = false, length = 80) private String district;
        @Column(name = "state_name", nullable = false, length = 80) private String stateName;
        @Column(name = "organic_certified_claim", nullable = false) private Boolean organicCertifiedClaim = false;
        @Column(name = "verification_note", nullable = false, length = 255) private String verificationNote = "Self-declared by farmer pending field audit";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getFarmerUserId() { return farmerUserId; }
        public void setFarmerUserId(Long farmerUserId) { this.farmerUserId = farmerUserId; }
        public String getFarmName() { return farmName; }
        public void setFarmName(String farmName) { this.farmName = farmName; }
        public String getDistrict() { return district; }
        public void setDistrict(String district) { this.district = district; }
        public String getStateName() { return stateName; }
        public void setStateName(String stateName) { this.stateName = stateName; }
        public Boolean getOrganicCertifiedClaim() { return organicCertifiedClaim; }
        public void setOrganicCertifiedClaim(Boolean organicCertifiedClaim) { this.organicCertifiedClaim = organicCertifiedClaim; }
        public String getVerificationNote() { return verificationNote; }
        public void setVerificationNote(String verificationNote) { this.verificationNote = verificationNote; }
    }

    @Entity @Table(name = "farm_locations")
    public static class FarmLocationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "farm_id", nullable = false, unique = true) private Long farmId;
        @Column(name = "approx_zone", nullable = false, length = 120) private String approxZone;
        @Column(nullable = false) private Double latitude;
        @Column(nullable = false) private Double longitude;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getFarmId() { return farmId; }
        public void setFarmId(Long farmId) { this.farmId = farmId; }
        public String getApproxZone() { return approxZone; }
        public void setApproxZone(String approxZone) { this.approxZone = approxZone; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
    }

    @Entity @Table(name = "service_areas")
    public static class ServiceAreaEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "region_name", nullable = false, length = 100) private String regionName;
        @Column(name = "center_lat", nullable = false) private Double centerLat;
        @Column(name = "center_lng", nullable = false) private Double centerLng;
        @Column(name = "radius_km", nullable = false) private Integer radiusKm = 50;
        @Column(nullable = false) private Boolean active = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getRegionName() { return regionName; }
        public void setRegionName(String regionName) { this.regionName = regionName; }
        public Double getCenterLat() { return centerLat; }
        public void setCenterLat(Double centerLat) { this.centerLat = centerLat; }
        public Double getCenterLng() { return centerLng; }
        public void setCenterLng(Double centerLng) { this.centerLng = centerLng; }
        public Integer getRadiusKm() { return radiusKm; }
        public void setRadiusKm(Integer radiusKm) { this.radiusKm = radiusKm; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }
}

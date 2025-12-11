package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.repository.RideRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

// Ride service
@Service
public class RideService {

    private static final String STATUS_REQUESTED = "REQUESTED";
    private static final String STATUS_ACCEPTED = "ACCEPTED";
    private static final String STATUS_COMPLETED = "COMPLETED";

    private final RideRepository rideDataRepo;

    public RideService(RideRepository rideDataRepo) {
        this.rideDataRepo = rideDataRepo;
    }

    public RideResponse createRide(CreateRideRequest request, String userId) {
        Ride ride = createRideEntity(request, userId);
        Ride savedRide = rideDataRepo.save(ride);
        return mapToResponse(savedRide);
    }

    public List<RideResponse> getUserRides(String userId) {
        return rideDataRepo.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<RideResponse> getPendingRideRequests() {
        return rideDataRepo.findByStatus(STATUS_REQUESTED)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public RideResponse acceptRide(String rideId, String driverId) {
        Ride ride = findRideById(rideId);
        checkStatus(ride, STATUS_REQUESTED, "Ride is not in REQUESTED status");
        
        updateDriver(ride, driverId);
        Ride updatedRide = rideDataRepo.save(ride);
        return mapToResponse(updatedRide);
    }

    public RideResponse completeRide(String rideId) {
        Ride ride = findRideById(rideId);
        checkStatus(ride, STATUS_ACCEPTED, "Ride must be ACCEPTED before completion");
        
        ride.setStatus(STATUS_COMPLETED);
        Ride completedRide = rideDataRepo.save(ride);
        return mapToResponse(completedRide);
    }

    private Ride createRideEntity(CreateRideRequest request, String userId) {
        Ride ride = new Ride();
        ride.setUserId(userId);
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus(STATUS_REQUESTED);
        ride.setCreatedAt(Date.from(Instant.now()));
        return ride;
    }

    private Ride findRideById(String rideId) {
        return rideDataRepo.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
    }

    private void checkStatus(Ride ride, String expectedStatus, String errorMsg) {
        if (!expectedStatus.equals(ride.getStatus())) {
            throw new BadRequestException(errorMsg);
        }
    }

    private void updateDriver(Ride ride, String driverId) {
        ride.setDriverId(driverId);
        ride.setStatus(STATUS_ACCEPTED);
    }

    private RideResponse mapToResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getUserId(),
                ride.getDriverId(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                ride.getStatus(),
                ride.getCreatedAt()
        );
    }
}


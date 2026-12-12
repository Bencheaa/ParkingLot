package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.common.CarPhotoDto;
import com.parking.parkinglot.entities.CarPhoto;
import com.parking.parkinglot.entities.Cars;
import com.parking.parkinglot.entities.User;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class CarsBean {
    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    Validator validator;

    public List<CarDto> findAllCars() {
        LOG.info("findAllCars");
        try {
            TypedQuery<Cars> typedQuery = entityManager.createQuery("SELECT c FROM Cars c", Cars.class);
            List<Cars> cars = typedQuery.getResultList();
            return copyCarsToDto(cars);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    private List<CarDto> copyCarsToDto(List<Cars> cars) {
        List<CarDto> carDtoList = new ArrayList<>();
        for (Cars car : cars) {
            carDtoList.add(copyCarToDto(car));
        }
        return carDtoList;
    }

    private CarDto copyCarToDto(Cars car) {
        return new CarDto(car.getId(), car.getLicensePlate(), car.getParkingSpot(),
                car.getOwner().getUsername(), car.getOwner().getId());
    }

    public CarDto findById(Long carId) {
        LOG.info("findById");
        Cars car = entityManager.find(Cars.class, carId);
        return car == null ? null : copyCarToDto(car);
    }

    public void addPhotoToCar(Long carId, String filename, String fileType, byte[] fileContent) {
        LOG.info("addPhotoToCar");
        Cars car = entityManager.find(Cars.class, carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found.");
        }

        CarPhoto photo = car.getPhoto();
        boolean newPhoto = photo == null;
        if (newPhoto) {
            photo = new CarPhoto();
            photo.setCar(car);
            car.setPhoto(photo);
        }
        // Updating the existing row keeps the one-photo constraint valid during replacement.
        photo.setFilename(filename);
        photo.setFileType(fileType);
        photo.setFileContent(fileContent);
        if (newPhoto) {
            entityManager.persist(photo);
        }
    }

    public CarPhotoDto findPhotoByCarId(Long carId) {
        LOG.info("findPhotoByCarId");
        List<CarPhoto> photos = entityManager
                .createQuery("SELECT p FROM CarPhoto p WHERE p.car.id = :id", CarPhoto.class)
                .setParameter("id", carId)
                .getResultList();
        if (photos.isEmpty()) {
            return null;
        }
        CarPhoto photo = photos.get(0);
        return new CarPhotoDto(photo.getId(), photo.getFilename(), photo.getFileType(), photo.getFileContent());
    }

    public boolean updateCar(Long carId, String licensePlate, String parkingSpot, Long userId) {
        LOG.info("updateCar");
        Cars car = entityManager.find(Cars.class, carId);
        User user = entityManager.find(User.class, userId);
        if (car == null || user == null) {
            return false;
        }
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        User oldUser = car.getOwner();
        oldUser.getCars().remove(car);

        user.getCars().add(car);
        car.setOwner(user);

        return true;
    }

    /**
     * Checks the values against the constraints of the Cars entity and against the other cars.
     * An empty list means the car can be saved.
     */
    public List<String> validateCar(Long carId, String licensePlate, String parkingSpot, Long userId) {
        LOG.info("validateCar");
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<Cars> violation : validator.validateValue(Cars.class, "licensePlate", licensePlate)) {
            errors.add(violation.getMessage());
        }
        for (ConstraintViolation<Cars> violation : validator.validateValue(Cars.class, "parkingSpot", parkingSpot)) {
            errors.add(violation.getMessage());
        }
        if (isUsedByAnotherCar("SELECT c.id FROM Cars c WHERE c.licensePlate = :value", licensePlate, carId)) {
            errors.add("Another car already has this license plate.");
        }
        if (isUsedByAnotherCar("SELECT c.id FROM Cars c WHERE c.parkingSpot = :value", parkingSpot, carId)) {
            errors.add("Another car already uses this parking spot.");
        }
        if (userId == null || entityManager.find(User.class, userId) == null) {
            errors.add("Choose an existing owner.");
        }
        return errors;
    }

    private boolean isUsedByAnotherCar(String query, String value, Long carId) {
        if (value == null) {
            return false;
        }
        return entityManager.createQuery(query, Long.class)
                .setParameter("value", value)
                .getResultList()
                .stream()
                .anyMatch(id -> !id.equals(carId));
    }

    public void deleteCarsByIds(List<Long> carIds) {
        LOG.info("deleteCarsByIds");
        for (Long carId : carIds) {
            Cars car = entityManager.find(Cars.class, carId);
            if (car != null) {
                entityManager.remove(car);
            }
        }
    }

    public void createCar(String licensePlate, String parkingSpot, Long userId)
    {
        LOG.info("createCar");
        Cars car = new Cars();
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        User user=entityManager.find(User.class, userId);
        user.getCars().add(car);
        car.setOwner(user);

        entityManager.persist(car);
    }


}


package com.secondhand.backend.repository;

import com.secondhand.backend.entity.AdStatus;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {
    List<Advertisement> findByOwner(User owner);
    List<Advertisement> findByStatus(AdStatus status);

    // جست‌وجوی ساده در میان آگهی‌های فعال (ACTIVE)؛ فیلترهای بیشتر در لایه سرویس انجام می‌شود
    List<Advertisement> findByStatusAndTitleContainingIgnoreCase(AdStatus status, String keyword);
}

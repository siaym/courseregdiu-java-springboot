package com.courseregdiu.settings.repository;

import com.courseregdiu.settings.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, String> {
}

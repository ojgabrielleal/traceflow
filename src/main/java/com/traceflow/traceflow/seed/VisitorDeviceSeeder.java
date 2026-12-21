package com.traceflow.traceflow.seed;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeder de desenvolvimento responsável por criar dispositivos visitantes de exemplo.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VisitorDeviceSeeder {

	public static final String DEVICE_TOKEN_DESKTOP = "seed-device-desktop-001";
	public static final String DEVICE_TOKEN_MOBILE = "seed-device-mobile-002";

	private final VisitorDeviceRepository visitorDeviceRepository;

	public List<VisitorDevice> seed(UUID defaultUserId) {
		List<VisitorDevice> devices = new ArrayList<>();

		devices.add(createIfAbsent(
			VisitorDevice.builder()
				.deviceToken(DEVICE_TOKEN_DESKTOP)
				.fingerprintHash("a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f60001")
				.userId(defaultUserId)
				.userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131.0.0.0 Safari/537.36")
				.language("pt-BR")
				.timezone("America/Sao_Paulo")
				.screenResolution("1920x1080")
				.lastIp("127.0.0.1")
				.lastLocation(Map.of("country", "BR", "city", "Sao Paulo"))
				.build()
		));

		devices.add(createIfAbsent(
			VisitorDevice.builder()
				.deviceToken(DEVICE_TOKEN_MOBILE)
				.fingerprintHash("a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f60002")
				.userId(null)
				.userAgent("Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 Mobile/15E148")
				.language("pt-BR")
				.timezone("America/Sao_Paulo")
				.screenResolution("390x844")
				.lastIp("192.168.0.10")
				.lastLocation(Map.of("country", "BR", "city", "Curitiba"))
				.build()
		));

		return devices;
	}

	private VisitorDevice createIfAbsent(VisitorDevice candidate) {
		Optional<VisitorDevice> existing = visitorDeviceRepository.findByDeviceToken(candidate.getDeviceToken());

		if (existing.isPresent()) {
			return existing.get();
		}

		VisitorDevice saved = visitorDeviceRepository.save(candidate);

		log.info("VisitorDeviceSeeder: dispositivo de exemplo criado ({}).", saved.getDeviceToken());
		return saved;
	}
}

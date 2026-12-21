package com.glad.api.storage;

import java.util.UUID;

public interface PhotoStorage {

	void store(UUID employeeId, byte[] photo);
}

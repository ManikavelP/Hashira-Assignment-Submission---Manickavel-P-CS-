package org.hashira.model;

import java.util.Map;

/**
 * Represents the entire JSON input file structure.
 * Uses a Map to handle the dynamic keys for shares (e.g., "1", "2", "3").
 */
public class InputData {
    public Keys keys;
    public Map<String, ShareData> shares;
}
package com.audioprocessing.model;

import java.util.Map;
import java.util.HashMap;


public class InitializingProfile {
    private static InitializingProfile instance;
    private Map<String, ProcessingPipeline> profiles;

    private InitializingProfile() {
        profiles = new HashMap<>();
    }

    public static InitializingProfile getInstance() {
        if(instance == null) {
            instance = new InitializingProfile();
        }
        return instance;
    }

    public void setProfile(String name, ProcessingPipeline pipeline, boolean editMode) throws Exception {

        if(editMode) {
            profiles.put(name, pipeline);
        }
        else {
            if(profiles.containsKey(name)) {
                throw new Exception("This profile name has existed!");
            }

            profiles.put(name, pipeline);
        }
    }

    public Map<String, ProcessingPipeline> getAllProfiles() {
        return profiles;
    }

    public void deleteProfile(String name) {
        profiles.remove(name);
    }

    public ProcessingPipeline getPipeline(String name) {
        return profiles.get(name);
    }
}

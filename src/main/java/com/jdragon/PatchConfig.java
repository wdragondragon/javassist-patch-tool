package com.jdragon;

import java.util.List;

/** JSON 配置对应的类 */
class PatchConfig {
    private String targetDir;
    private List<PatchClass> classes;

    public String getTargetDir() {
        return targetDir;
    }

    public void setTargetDir(String targetDir) {
        this.targetDir = targetDir;
    }

    public List<PatchClass> getClasses() {
        return classes;
    }

    public void setClasses(List<PatchClass> classes) {
        this.classes = classes;
    }
}

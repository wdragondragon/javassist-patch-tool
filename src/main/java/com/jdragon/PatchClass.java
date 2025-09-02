package com.jdragon;

import java.util.List;

class PatchClass {
    private String className;
    private List<AnnotationConfig> annotations;
    private List<MethodConfig> modifyMethods;
    private List<MethodConfig> addMethods;
    private List<MethodConfig> removeMethods;

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<AnnotationConfig> getAnnotations() {
        return annotations;
    }

    public void setAnnotations(List<AnnotationConfig> annotations) {
        this.annotations = annotations;
    }

    public List<MethodConfig> getModifyMethods() {
        return modifyMethods;
    }

    public void setModifyMethods(List<MethodConfig> modifyMethods) {
        this.modifyMethods = modifyMethods;
    }

    public List<MethodConfig> getAddMethods() {
        return addMethods;
    }

    public void setAddMethods(List<MethodConfig> addMethods) {
        this.addMethods = addMethods;
    }

    public List<MethodConfig> getRemoveMethods() {
        return removeMethods;
    }

    public void setRemoveMethods(List<MethodConfig> removeMethods) {
        this.removeMethods = removeMethods;
    }
}

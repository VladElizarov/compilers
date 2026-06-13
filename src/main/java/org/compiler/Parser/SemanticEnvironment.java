package org.compiler.Parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SemanticEnvironment {
    private final SemanticEnvironment parent;
    private final Map<String, VariableInfo> variables;

    public SemanticEnvironment() {
        this(null);
    }

    public SemanticEnvironment(SemanticEnvironment parent) {
        this.parent = parent;
        this.variables = new HashMap<>();
    }

    public boolean defineVariable(String name, boolean isInitialized) {
        if (variables.containsKey(name)) {
            return false;
        }

        variables.put(name, new VariableInfo(name, this, isInitialized));
        return true;
    }

    public void markVariableAsUsed(String name) {
        if (variables.containsKey(name)) {
            variables.get(name).setUsed(true);
            return;
        }

        if (parent != null) {
            parent.markVariableAsUsed(name);
        }
    }

    public void markVariableAsInitialized(String name) {
        if (variables.containsKey(name)) {
            variables.get(name).setInitialized(true);
            return;
        }

        if (parent != null) {
            parent.markVariableAsInitialized(name);
        }
    }

    public boolean isVariableDefined(String name) {
        if (variables.containsKey(name)) {
            return true;
        }

        return parent != null && parent.isVariableDefined(name);
    }

    public boolean isVariableInitialized(String name) {
        if (variables.containsKey(name)) {
            return variables.get(name).isInitialized();
        }

        if (parent != null) {
            return parent.isVariableInitialized(name);
        }

        return false;
    }

    public List<String> getUnusedVariables() {
        List<String> unused = new ArrayList<>();

        for (VariableInfo info : variables.values()) {
            if (!info.isUsed()) {
                unused.add(info.getName());
            }
        }

        return unused;
    }

    public List<String> getUninitializedVariables() {
        List<String> uninitialized = new ArrayList<>();

        for (VariableInfo info : variables.values()) {
            if (!info.isInitialized()) {
                uninitialized.add(info.getName());
            }
        }

        return uninitialized;
    }

    private static class VariableInfo {
        private final String name;
        private final SemanticEnvironment scope;
        private boolean used;
        private boolean initialized;

        public VariableInfo(String name, SemanticEnvironment scope, boolean initialized) {
            this.name = name;
            this.scope = scope;
            this.initialized = initialized;
            this.used = false;
        }

        public String getName() {
            return name;
        }

        public boolean isUsed() {
            return used;
        }

        public void setUsed(boolean used) {
            this.used = used;
        }

        public boolean isInitialized() {
            return initialized;
        }

        public void setInitialized(boolean initialized) {
            this.initialized = initialized;
        }
    }
}
package com.ot.testing.Testing.basicserver.EnumTesting;

public enum Behavioural {
	ZIP {
        @Override
        public String extension() {
            return ".zip";
        }
    },

    GZIP {
        @Override
        public String extension() {
            return ".gz";
        }
    };

    public abstract String extension();
}

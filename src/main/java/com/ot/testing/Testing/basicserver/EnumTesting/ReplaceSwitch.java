package com.ot.testing.Testing.basicserver.EnumTesting;

public enum ReplaceSwitch {

	    GET {
	        @Override
	        public void execute() {
	            System.out.println("GET handler");
	        }
	    },

	    POST {
	        @Override
	        public void execute() {
	            System.out.println("POST handler");
	        }
	    };

	    public abstract void execute();
}

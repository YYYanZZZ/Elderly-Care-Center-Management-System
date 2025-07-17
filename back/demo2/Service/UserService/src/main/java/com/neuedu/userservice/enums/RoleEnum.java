package com.neuedu.userservice.enums;

public enum RoleEnum {
        ADMIN(1, "admin"),
        CAREGIVER(2, "caregiver");
        private final Integer id;
        private final String roleName;

        RoleEnum(int id, String roleName) {
                this.id=id;
                this.roleName=roleName;
        }
        public Integer getRoleId() {
                return id;
        }

        public String getroleName() {
                return roleName;
        }

}

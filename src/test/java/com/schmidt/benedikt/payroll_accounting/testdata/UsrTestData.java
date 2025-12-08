package com.schmidt.benedikt.payroll_accounting.testdata;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;

public class UsrTestData {
    public static Usr defaultEntry() {
        Usr usr = new Usr();
        usr.setId(1L);
        usr.setUsrname("sunpar");
        usr.setClient(ClientTestData.defaultEntry());
        return usr;
    }
}

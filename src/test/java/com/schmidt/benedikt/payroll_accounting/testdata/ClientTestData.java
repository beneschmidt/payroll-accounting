package com.schmidt.benedikt.payroll_accounting.testdata;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;

public class ClientTestData {
    public static Client defaultEntry() {
        Client googleClient = new Client();
        googleClient.setName("google");
        return googleClient;
    }
}

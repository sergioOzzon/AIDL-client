// AidlInterface.aidl
package com.sergioozzon.aidlserver;

// Declare any non-default types here with import statements

interface AidlInterface {

     int getPID();

     int getConnectionCount();

     void setDisplayValue(String packageName, int pid, String data);

}
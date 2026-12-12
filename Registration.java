public class Registration{

private int registrationId;
private int attendeeId;
private int sessionId;

private Registration(registrationId, attendeeId, sessionId){
    this.registrationId = registrationId;
    this.attendeeId = attendeeId;
    this.sessionId = sessionId;

}

public getRegistrationId(){
    return registrationId;
}

public getAttendeeId(){
    return attendeeId;
}
public getSessionId(){
    return sessionId;
}

//overriding the toString built in bec it prints Registration@somehashcode not the actual data
public string toString(){
    return "Registration number : " + registrationId +
               " (attendee " + attendeeId + ", session " + sessionId + ")";
}
    
}
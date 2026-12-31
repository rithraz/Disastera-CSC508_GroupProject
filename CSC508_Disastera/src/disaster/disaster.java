package disaster;

public class disaster {
	
    private String id;
    private String type;
    private String country;
    private String location;
    private int severity;
    private int affectedPeople;
    private String status;
    private String date;

    //normal constructor
    public disaster(String id, String type, String country, String location,
                    int severity, int affectedPeople, String status, String date) {
        this.id = id;
        this.type = type;
        this.country = country;
        this.location = location;
        this.severity = severity;
        this.affectedPeople = affectedPeople;
        this.status = status;
        this.date = date;
    }

    //getter
    public String getId() {
    	return id; 
    }
   
    public String getType() {
    	return type; 
    }
    public String getCountry() { 
    	return country; 
    }
    public String getLocation() { 
    	return location; 
    }
    public int getSeverity() { 
    	return severity; 
    }
    public int getAffectedPeople() { 
    	return affectedPeople; 
    }
    public String getStatus() { 
    	return status; 
    }
    
    public String getDate() {
    	return date; 
    }

    //setter
    public void setId(String id) {
		this.id = id;
	}

	public void setType(String type) {
		this.type = type;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setSeverity(int severity) {
		this.severity = severity;
	}

	public void setAffectedPeople(int affectedPeople) {
		this.affectedPeople = affectedPeople;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setDate(String date) {
		this.date = date;
	}

	
	//import or write file 
    public String toFileString() {
        return id + "|" + type + "|" + country + "|" + location + "|"
                + severity + "|" + affectedPeople + "|" + status + "|" + date;
    }

    //tostring
    public String toString() {
        return id + " - " + type + " (" + location + ", " + country + ") | Sev: "
                + severity + " | Status: " + status;
    }
}
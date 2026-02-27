package uk.ac.soton.comp2300.sexual_health_journal.model.data;

public class Resource {
    private int resourceID;
    private String resourceTitle;
    private String summary;
    private String adviceInfo;
    private String image;
    private String scenarioInfo;
    private String url;
    // New
    private String recommendedSex;
    private String resourceSentiment;


    public Resource (int resourceID, String resourceTitle, String summary, String adviceInfo, String image, String scenarioInfo, String url, String recommendedSex, String resourceSentiment) {
        this.resourceID = resourceID; // set to any value when creating Resource
        this.resourceTitle = resourceTitle;
        this.summary = summary;
        this.adviceInfo = adviceInfo;
        this.image = image;
        this.scenarioInfo = scenarioInfo;
        this.url = url;
        this.recommendedSex = recommendedSex;
        this.resourceSentiment = resourceSentiment;
    }

    public int getResourceID() {
        return resourceID;
    }
    public String getresourceTitle() {
        return resourceTitle;
    }
    public String getSummary() {
        return summary;
    }
    public String getAdviceInfo() {
        return adviceInfo;
    }
    public String getimage() {
        return image;
    }
    public String getscenarioInfo() {
        return scenarioInfo;
    }
    public String geturl() {
        return url;
    }

    public String getRecommendedSex() {
        return recommendedSex;
    }

    public String getresourceSentiment() {
        return resourceSentiment;
    }

    // Essentially Useless
    public void setresourceID(int resourceID) {
        this.resourceID = resourceID;
    }

    public void setresourceTitle(String resourceTitle) {this.resourceTitle = resourceTitle;}
    public void setsummary(String summary) {this.summary = summary;}
    public void setadviceInfo(String adviceInfo) {this.adviceInfo = adviceInfo;}
    public void setimage(String image) {this.image = image;}
    public void setscenarioInfo(String scenarioInfo) {this.scenarioInfo = scenarioInfo;}
    public void seturl(String url) {this.url = url;}
    public void setRecommendedSex(String recommendedSex) {this.recommendedSex = recommendedSex;}
    public void setresourceSentiment(String resourceSentiment) {
        this.resourceSentiment = resourceSentiment;
    }

}

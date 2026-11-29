/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.model;

/**
 *
 * @author HERNAWATI
 */
import java.io.Serializable;
public class Dosen implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nip;
    private String namaDosen;
    private String bidangKeahlian;

    public Dosen(String nip, String namaDosen, String bidangKeahlian) {
        this.nip = nip;
        this.namaDosen = namaDosen;
        this.bidangKeahlian = bidangKeahlian;
    }

    public String getNip() { return nip; }
    public void setNip(String nip) { this.nip = nip; }
    public String getNamaDosen() { return namaDosen; }
    public void setNamaDosen(String namaDosen) { this.namaDosen = namaDosen; }
    public String getBidangKeahlian() { return bidangKeahlian; }
    public void setBidangKeahlian(String bidangKeahlian) { this.bidangKeahlian = bidangKeahlian; }

    @Override
    public String toString() {
        return namaDosen;
    }
    
}

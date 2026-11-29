/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.util;

/**
 *
 * @author HERNAWATI
 */
public class HasilOperasi<T> {
    private final boolean sukses;
    private final String pesan;
    private final T data;

    public HasilOperasi(boolean sukses, String pesan, T data) {
        this.sukses = sukses;
        this.pesan = pesan;
        this.data = data;
    }

    public boolean isSukses() { return sukses; }
    public String getPesan() { return pesan; }
    public T getData() { return data; }
}

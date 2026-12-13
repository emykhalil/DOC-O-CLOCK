/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;
import java.util.List;
import java.time.LocalDate;
/**
 *
 * @author belal khaled
 */
public abstract class Report {
    protected abstract String getTitle();
    protected abstract List<String> collectLines();
    public final String generate()
    {
        String report="";
       report += getTitle() + "\n";
       report+="---------------\n";
       List<String> lines = collectLines();
    if (lines.isEmpty()) {
        report += "No data.\n";
    } else {
        for (String line : lines) {
            report += line + "\n";
    }
}
    report += "---------------\n";
    report+="Generated on: "+LocalDate.now();
    return report;
    }
}

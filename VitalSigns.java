
package finalproject.backend;

public class VitalSigns {

    private String bloodPressure;
    private int heartRate;
    private double temperature;
    private int oxygen;
    //attributes for gui
    private boolean valid;
    private String validationMessage; 

    public VitalSigns(String bloodPressure, int heartRate,
                      double temperature, int oxygen) {

        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.oxygen = oxygen;

        validate();
    }

    // if oxygen % inputed: extra constructor
    public VitalSigns(String bloodPressure, int heartRate,
                      double temperature, String oxygen) {

        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.temperature = temperature;

        // normalize oxygen input kolo
        String value = oxygen == null ? "" : oxygen.trim();
        // oxygen level can be digit 0-9 (per units space) and can
        //have whitespace and an extra 1 optional %
        // kol da validations for the ox levels ybaa accepted
        //yaane msln 98% sah w 98 % sah brdo w 98 sah etc
        boolean oxygenFormatValid =
                value.matches("\\d+\\s*%?");

        //lao tele3 valid
        //replace % b whitespace
        // replace any whitespace at the end or start fel inp
        //so kda inp becomes int bs
        if (oxygenFormatValid) {
            // value hwa el feh inp oxygen level ka string
            value = value.replace("%", "").trim();

            this.oxygen = 0;

            for (int i = 0; i < value.length(); i++) {
                int digit = value.charAt(i) - '0'; 
                //digit is rkam wahed mn el oxygen so 98 bcms 9,8

                // prevent values above 100
                if (this.oxygen > 10 ||
                        (this.oxygen == 10 && digit > 0)) {
                    oxygenFormatValid = false;
                    break;
                }

                this.oxygen = this.oxygen * 10 + digit;
            }

            if (!oxygenFormatValid) {
                this.oxygen = -1;
            }

        } else {
            this.oxygen = -1;
        }

        validate(oxygenFormatValid);
    }

    // Validate all vital signs
    private void validate() {
        validate(true);
    }

    private void validate(boolean oxygenFormatValid) {
        //empty error text stringbuilder fel awel
        StringBuilder errors = new StringBuilder();

        //blood pressure validation
        if (bloodPressure == null ||
                bloodPressure.trim().isEmpty()) {

            errors.append("Blood pressure cannot be empty. ");
        //hn7ot f stringbuilder en BP is empty ka text
        } else {

            String value = bloodPressure.trim();

            if (!value.matches("\\d+/\\d+")) {

                errors.append(
                    "Blood pressure must follow the format systolic/diastolic (e.g. 120/80) ya DOCTOR. "
                );

            } else {

                String[] parts = value.split("/");

                if (parts[0].matches("0+") ||
                        parts[1].matches("0+")) {

                    errors.append(
                        "Blood pressure values must be positive. "
                    );
                }
            }
        }

        // Heart rate validation
        if (heartRate <= 0) {

            errors.append(
                "Heart rate must be a positive number. "
            );
        }

        // Temperature validation
        if (!Double.isFinite(temperature) ||
                temperature <= 0) {

            errors.append(
                "Temperature must be a positive, finite number in Celsius. "
            );
        }

        // Oxygen validation
        if (!oxygenFormatValid) {

            errors.append(
                "Oxygen must be a whole number, optionally followed by one % sign. "
            );

        } else if (oxygen < 0 || oxygen > 100) {

            errors.append(
                "Oxygen saturation must be between 0 and 100%. "
            );
        }

        // lao baad kol dol, el errors stringbuilder feha text 
        //A.K.A en feh error fel inp fel fields di
        //it will print these errors
        // lao tl3t fadya fa s3tha hntb3 el valid msg
        if (errors.length() == 0) {

            valid = true;
            validationMessage = "";

        } else {

            valid = false;
            validationMessage = errors.toString().trim();

            System.out.println(validationMessage);
        }
    }

    // getters 
    public String getBloodPressure() {
        return bloodPressure;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getOxygen() {
        return oxygen;
    }

    // Validation getters
    public boolean isValid() {
        return valid;
    }

    public String getValidationMessage() {
        return validationMessage;
    }
}

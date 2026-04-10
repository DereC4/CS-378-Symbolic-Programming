//       GSN    21 Sep 18
// 

final class asg3test
{


// insert your generated code here

  public static double battery(double current, double internal_resistance, double voltage) {
    double loss_voltage = (internal_resistance * current);
    double terminal_voltage = (voltage - loss_voltage);
    return terminal_voltage;
  }
  public static double angmom(double radius, double mass, double velocity) {
    double moment_of_inertia = (mass * Math.pow(radius, 2));
    double omega = (velocity / radius);
    double angular_momentum = (omega * moment_of_inertia);
    return angular_momentum;
  }
  public static double lens(double subject_distance, double focal_length) {
    double image_distance = (1 / ((1 / focal_length) - (1 / subject_distance)));
    double magnification = (-(image_distance / subject_distance));
    return magnification;
  }
  public static double lift(double weight, double height, double time) {
    double force = weight;
    double speed = (height / time);
    double power = (force * speed);
    return power;
  }


    public static void main(String args[]) {
      System.out.println("battery = " + battery(0.3, 4.0, 12.0));
      System.out.println("angmom = " + angmom(4.0, 2.0, 3.0));
      System.out.println("lens = " + lens(6.0, 9.0));
      System.out.println("lift = " + lift(700.0, 8.0, 10.0));
   }
}
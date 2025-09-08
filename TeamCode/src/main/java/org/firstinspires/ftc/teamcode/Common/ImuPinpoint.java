package org.firstinspires.ftc.teamcode.Common;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;


public class ImuPinpoint implements ImuInterface {

    // Note: Logitech 310 button mappings can be referenced here
    // https://gm0.org/en/latest/docs/software/tutorials/gamepad.html
    private LinearOpMode _opMode;
    private HardwareMap _hardwareMap;
    private ParameterLogger _logger;
    //private IMU _imu = null;
    private GoBildaPinpointDriver _pinpoint;

    private String _paramXinches = "Pinpoint X inches";
    private String _paramYinches = "Pinpoint Y inches";
    private String _paramAngleDegrees = "Pinpoint Angle Degrees";

    public ImuPinpoint(LinearOpMode opMode, ParameterLogger logger, boolean resetIMU){

        _opMode = opMode;
        _hardwareMap = opMode.hardwareMap;
        _logger = logger;

        init(resetIMU);
    }

    private void init(boolean resetIMU) {

        // Get a reference to the sensor
        _pinpoint = _hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        /*
         *  Set the odometry pod positions relative to the point that you want the position to be measured from.
         *
         *  The X pod offset refers to how far sideways from the tracking point the X (forward) odometry pod is.
         *  Left of the center is a positive number, right of center is a negative number.
         *
         *  The Y pod offset refers to how far forwards from the tracking point the Y (strafe) odometry pod is.
         *  Forward of center is a positive number, backwards is a negative number.
         */
        //_pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        /*
         * Set the kind of pods used by your robot. If you're using goBILDA odometry pods, select either
         * the goBILDA_SWINGARM_POD, or the goBILDA_4_BAR_POD.
         * If you're using another kind of odometry pod, uncomment setEncoderResolution and input the
         * number of ticks per unit of your odometry pod.  For example:
         *     pinpoint.setEncoderResolution(13.26291192, DistanceUnit.MM);
         */
        _pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        /*
         * Set the direction that each of the two odometry pods count. The X (forward) pod should
         * increase when you move the robot forward. And the Y (strafe) pod should increase when
         * you move the robot to the left.
         */
        _pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);

        /*
         * Before running the robot, recalibrate the IMU. This needs to happen when the robot is stationary
         * The IMU will automatically calibrate when first powered on, but recalibrating before running
         * the robot is a good idea to ensure that the calibration is "good".
         * resetPosAndIMU will reset the position to 0,0,0 and also recalibrate the IMU.
         * This is recommended before you run your autonomous, as a bad initial calibration can cause
         * an incorrect starting value for x, y, and heading.
         */
        if (resetIMU)
            reset();

        // Add all of the parameters you want to see on the driver hub display.
        _logger.addParameter(_paramXinches);
        _logger.addParameter(_paramYinches);
        _logger.addParameter(_paramAngleDegrees);
    }

    @Override
    public void reset() {
        _pinpoint.resetPosAndIMU();

        // Set the location of the robot - this should be the place you are starting the robot from
        //_pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
    }

    @Override
    public double getYaw() {
        return _pinpoint.getHeading(AngleUnit.RADIANS);
    }

    @Override
    public void logStatus() {
        _pinpoint.update();
        Pose2D pose2D = _pinpoint.getPosition();

        _logger.updateParameter(_paramXinches, pose2D.getX(DistanceUnit.INCH));
        _logger.updateParameter(_paramYinches, pose2D.getY(DistanceUnit.INCH));
        _logger.updateParameter(_paramAngleDegrees, pose2D.getHeading(AngleUnit.DEGREES));
    }
}
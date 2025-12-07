package Domaine;

import java.util.List;

public class PolygonValidator {

    public static boolean estValide (List<Point> sommets){
        if(sommets == null || sommets.size()<3){
            return false;
        }

        return !aAutoIntersection(sommets);
    }

    private static boolean aAutoIntersection(List<Point> sommets){
        int n = sommets.size();

        for (int i = 0; i < n; i++) {
            Point p1 = sommets.get(i);
            Point p2 = sommets.get((i+1)% n);

            for (int j = i + 2; j < n; j++) {
                if (j == (i+n -1) % n) continue;

                Point p3 = sommets.get(j);
                Point p4 = sommets.get((j+1)% n);

                if (segmentsSecroisent(p1,p2,p3,p4)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean segmentsSecroisent(Point p1, Point p2, Point p3, Point p4){
        int d1 = direction(p3,p4,p1);
        int d2 = direction (p3,p4,p2);
        int d3 = direction (p1,p2,p3);
        int d4 = direction (p1,p2,p4);

        if (((d1 >0 && d2 < 0) || (d1 <0 && d2 > 0))&&
                ((d3 > 0 && d4 < 0) || (d3 <0 && d4 > 0))){
            return true;
        }

        if (d1 == 0 && surSegment(p3,p1,p4))return true;
        if (d2 == 0 && surSegment(p3,p2,p4))return true;
        if (d3 == 0 && surSegment(p1,p3,p2))return true;
        if(d4 == 0 && surSegment(p1,p4,p2))return true;

        return false;
    }

    private  static int direction (Point p1, Point p2, Point p3){
        int val = (p2.getPositionY()- p1.getPositionY()) * (p3.getPositionX()- p2.getPositionX())-
                (p2.getPositionX() - p1.getPositionX())* (p3.getPositionY() - p2.getPositionY());
        return Integer.compare(val,0);
    }

    private static boolean surSegment(Point q1, Point p, Point q2){
        return p.getPositionX() <= Math.max (q1.getPositionX(), q2.getPositionX())&&
                p.getPositionX()>= Math.min(q1.getPositionX(), q2.getPositionX())&&
                p.getPositionY() <= Math.max(q1.getPositionY(), q2.getPositionY())&&
                p.getPositionY() >= Math.min(q1.getPositionY(),q2.getPositionY());
    }

    public static double calculerDistance(Point p1, Point p2){
        int dx = p2.getPositionX() - p1.getPositionX();
        int dy = p2.getPositionY() - p1.getPositionY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static boolean pointDansPolygone(Point point, List<Point>polygone){
        int intersections = 0;
        int n = polygone.size();

        for (int i = 0; i < n; i++) {
            Point p1 = polygone.get(i);
            Point p2 = polygone.get((i+1)% n);

            if (rayIntersecteSegment(point, p1, p2)){
                intersections++;
            }
        }

        return (intersections % 2) == 1;
    }

    private static boolean rayIntersecteSegment(Point point, Point p1, Point p2){
        int px= point.getPositionX();
        int py= point.getPositionY();

        int p1x = p1.getPositionX();
        int p1y = p1.getPositionY();
        int p2x = p2.getPositionX();
        int p2y = p2.getPositionY();

        if ((p1y > py)==(p2y > py))return false;

        double xIntersect = (double)(p2x - p1x) *(py - p1y) / (p2y - p1y) + p1x;

        return xIntersect >= px;
    }






}

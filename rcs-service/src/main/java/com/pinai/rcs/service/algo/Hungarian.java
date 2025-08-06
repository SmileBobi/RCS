package com.pinai.rcs.service.algo;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 〈一句话功能简述〉
 * 〈功能详细描述〉
 *
 * @author 18062783
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 **/
@Slf4j
public class Hungarian {
    static final int STAR_ZERO = 1;
    static final int PRIME_ZERO = 2;

    public static boolean assign(List<List<Integer>> costMatrixlist, List<Integer> assignment) {

        if (costMatrixlist.size() == 0) {
            return false;
        }

        int rows = costMatrixlist.size();
        int cols = costMatrixlist.get(0).size();
        Integer[][] matrix = new Integer[rows][cols];

        for (int i = 0; i < costMatrixlist.size(); i++) {
            for (int j = 0; j < costMatrixlist.get(i).size(); j++) {
                matrix[i][j] = costMatrixlist.get(i).get(j);
            }
        }

        Boolean[] coveredRows = new Boolean[rows];
        for (int i = 0; i < rows; i++) {
            coveredRows[i] = false;
        }
        Boolean[] coveredCols = new Boolean[cols];
        for (int i = 0; i < cols; i++) {
            coveredCols[i] = false;
        }
        Integer[][] starMatrix = new Integer[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                starMatrix[i][j] = 0;
            }
        }

        Integer[][] primeMatrix = new Integer[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                primeMatrix[i][j] = 0;
            }
        }

        //step1
        if (rows <= cols) {
            for (int i = 0; i < rows; i++) {
                int rowsmin = matrix[i][0];
                for (int j = 1; j < cols; j++) {
                    if (rowsmin > matrix[i][j]) {
                        rowsmin = matrix[i][j];
                    }
                }
                for (int j = 0; j < cols; j++) {
                    matrix[i][j] -= rowsmin;
                    if (matrix[i][j] == 0
                            && !coveredRows[i]
                            && !coveredCols[j]) {
                        coveredRows[i] = true;
                        coveredCols[j] = true;

                        starMatrix[i][j] = STAR_ZERO;
                    }

                }
            }
        } else {
            for (int i = 0; i < cols; i++) {
                int colsmin = matrix[0][i];
                for (int j = 1; j < rows; j++) {
                    if (colsmin > matrix[j][i]) {
                        colsmin = matrix[j][i];
                    }
                }
                for (int j = 0; j < rows; j++) {
                    matrix[j][i] -= colsmin;
                    if (matrix[j][i] == 0
                            && !coveredRows[j]
                            && !coveredCols[i]) {
                        coveredRows[j] = true;
                        coveredCols[i] = true;

                        starMatrix[j][i] = STAR_ZERO;
                    }

                }
            }
        }


        StringBuffer logStr = new StringBuffer();
        logStr.append("coveredCols:");
        for (int i = 0; i < coveredCols.length; i++) {
            logStr.append(coveredCols[i]).append(" ");
        }
        log.info(logStr.toString());
        logStr.delete(0, logStr.length());

        logStr.append("starMatrix:");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                logStr.append(starMatrix[i][j]).append(" ");
            }
        }
        log.info(logStr.toString());
        logStr.delete(0, logStr.length());

        for (int i = 0; i < coveredRows.length; i++) {
            coveredRows[i] = false;
        }

        while (true) {
            int coveredColsTrueNum = 0;
            for (int i = 0; i < coveredCols.length; i++) {
                if (coveredCols[i]) {
                    coveredColsTrueNum++;
                }
            }
            //step2
            if (coveredColsTrueNum == Math.min(rows, cols)) {
                log.info("assignment successful");
                // 重新分配rows大小并重置为-1
                assignment.clear();
                for (int i = 0; i < rows; i++) {
                    assignment.add(-1);
                }
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (starMatrix[i][j] == STAR_ZERO) {
                            assignment.set(i, j);
                        }
                    }
                }
                return true;
            }

            //step3
            boolean zeroFound = true;
            boolean gotoStep5 = true;
            while (zeroFound) {
                zeroFound = false;
                for (int i = 0; i < cols; i++) {
                    if (!coveredCols[i]) {
                        for (int j = 0; j < rows; j++) {
                            if (!coveredRows[j] && matrix[j][i] == 0) {
                                primeMatrix[j][i] = PRIME_ZERO;
                                int starZeroNum = 0;
                                boolean starZeroBool = false;
                                for (int k = 0; k < starMatrix[j].length; k++) {
                                    starZeroNum++;
                                    if (starMatrix[j][k] == STAR_ZERO) {
                                        starZeroBool = true;
                                        break;
                                    }
                                }
                                if (!starZeroBool) {
                                    //step4
                                    log.info(j + "," + i + ".");
                                    int startRow = j;
                                    int startCol = i;

                                    starMatrix[startRow][startCol] = STAR_ZERO;
                                    for (int k = 0; k < rows; k++) {
                                        if (k == startRow) {
                                            continue;
                                        }
                                        if (starMatrix[k][startCol] == STAR_ZERO) {
                                            starMatrix[k][startCol] = 0;
                                            for (int l = 0; l < cols; l++) {
                                                if (primeMatrix[k][l] == PRIME_ZERO) {
                                                    starMatrix[k][l] = STAR_ZERO;
                                                    startCol = l;
                                                    startRow = k;
                                                    k = -1;
                                                    break;
                                                }
                                            }
                                        }
                                    }

                                    for (int k = 0; k < rows; k++) {
                                        for (int l = 0; l < cols; l++) {
                                            primeMatrix[k][l] = 0;
                                            if (starMatrix[k][l] == STAR_ZERO) {
                                                coveredCols[l] = true;
                                            }
                                        }
                                    }
                                    //step4 ends, break step3 loop
                                    zeroFound = false;
                                    i = cols;
                                    gotoStep5 = false;
                                    break;
                                } else {
                                    coveredRows[j] = true;
                                    coveredCols[starZeroNum - 1] = false;
                                    zeroFound = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            //step5
            if (gotoStep5) {
                int uncoverMin = Integer.MAX_VALUE;
                for (int i = 0; i < rows; i++) {
                    if (!coveredRows[i]) {
                        for (int j = 0; j < cols; j++) {
                            if (!coveredCols[j]) {
                                if (uncoverMin > matrix[i][j]) {
                                    uncoverMin = matrix[i][j];
                                }
                            }
                        }
                    }
                }

                for (int i = 0; i < rows; i++) {
                    if (coveredRows[i]) {
                        for (int j = 0; j < cols; j++) {
                            matrix[i][j] += uncoverMin;
                        }
                    }
                }

                for (int i = 0; i < cols; i++) {
                    if (!coveredCols[i]) {
                        for (int j = 0; j < rows; j++) {
                            matrix[j][i] -= uncoverMin;
                        }
                    }
                }
            }
        }
    }
}

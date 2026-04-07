import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class Lab2 extends JFrame implements ActionListener {
	JButton open = new JButton("Next Program");
	JTextArea result = new JTextArea(20,40);
	JLabel errors = new JLabel();
	JScrollPane scroller = new JScrollPane();
	
	public Lab2() {
		setLayout(new java.awt.FlowLayout());
		setSize(500,430);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		add(open); open.addActionListener(this);
		scroller.getViewport().add(result);
		add(scroller);
		add(errors);
	}
	
	public void actionPerformed(ActionEvent evt) {
		result.setText("");	//clear TextArea for next program
		errors.setText("");
		processProgram();
	}
	
	public static void main(String[] args) {
		Lab2 display = new Lab2();
		display.setVisible(true);
	}
	
	String getFileName() {
		JFileChooser fc = new JFileChooser();
		int returnVal = fc.showOpenDialog(this);
		if (returnVal == JFileChooser.APPROVE_OPTION)
			return fc.getSelectedFile().getPath();
		else
			return null;
	}
	
/************************************************************************/
/* Put your implementation of the processProgram method here.           */
/* Use the getFileName method to allow the user to select a program.    */
/* Then simulate the execution of that program.                         */
/* You may add any other methods that you think are appropriate.        */
/* However, you should not change anything in the code that I have      */
/* written.                                                             */
/************************************************************************/


// ===== Linked list node for program lines =====
private static class ProgramLine
{
    int lineNumber;
    String stmt;
    ProgramLine next;

    ProgramLine(int lineNumber, String stmt)
    {
        this.lineNumber = lineNumber;
        this.stmt = stmt;
    }
}

// ===== Linked list node for variables =====
private static class VarNode
{
    String name;
    double value;
    VarNode next;

    VarNode(String name, double value)
    {
        this.name = name;
        this.value = value;
    }
}

private ProgramLine progHead;
private VarNode varsHead;
private ProgramLine pendingJump;
private boolean hasError;

void processProgram()
{
    String filename = getFileName();

    if (filename == null)
    {
        return;
    }

    progHead = null;
    varsHead = null;
    pendingJump = null;
    hasError = false;

    if (!loadProgram(filename))
    {
        return;
    }

    executeProgram();
}

private boolean loadProgram(String filename)
{
    try
    {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        int lineNum = 1;
        ProgramLine tail = null;

        while ((line = br.readLine()) != null)
        {
            line = line.trim();

            if (line.length() == 0)
            {
                continue;
            }

            ProgramLine node = new ProgramLine(lineNum, line);

            if (progHead == null)
            {
                progHead = node;
            }
            else
            {
                tail.next = node;
            }

            tail = node;
            lineNum++;
        }

        br.close();

        if (progHead == null)
        {
            setError("Program file is empty.");
            return false;
        }

        return true;
    }
    catch (IOException e)
    {
        setError("Could not read file.");
        return false;
    }
}

private void executeProgram()
{
    ProgramLine ip = progHead;

    while (ip != null && !hasError)
    {
        String s = ip.stmt.trim();

        if (s.equals("END"))
        {
            return;
        }

        pendingJump = null;

        executeStatement(s);

        if (hasError)
        {
            return;
        }

        if (pendingJump != null)
        {
            ip = pendingJump;
        }
        else
        {
            ip = ip.next;
        }
    }

    if (!hasError)
    {
        setError("Missing END statement.");
    }
}

private void executeStatement(String s)
{
    if (s.startsWith("PRINT "))
    {
        doPrint(s);
        return;
    }

    if (s.startsWith("GOTO "))
    {
        doGoto(s);
        return;
    }

    if (s.startsWith("IF "))
    {
        doIf(s);
        return;
    }

    if (s.indexOf('=') >= 0)
    {
        doAssign(s);
        return;
    }

    setError("Invalid statement: " + s);
}

private void doPrint(String s)
{
    String varName = s.substring("PRINT ".length()).trim();

    if (varName.length() == 0)
    {
        setError("PRINT missing variable.");
        return;
    }

    Double val = getVarValueOrNull(varName);

    if (val == null)
    {
        return;
    }

    result.append(String.format("%.2f\n", val));
}

private void doGoto(String s)
{
    String arg = s.substring("GOTO ".length()).trim();

    int target;

    try
    {
        target = Integer.parseInt(arg);
    }
    catch (NumberFormatException e)
    {
        setError("GOTO target is not a valid integer: " + arg);
        return;
    }

    ProgramLine dest = getProgramLine(target);

    if (dest == null)
    {
        setError("GOTO to non-existent line: " + target);
        return;
    }

    pendingJump = dest;
}

private void doAssign(String s)
{
    int eq = s.indexOf('=');

    String varName = s.substring(0, eq).trim();
    String expr = s.substring(eq + 1).trim();

    if (varName.length() == 0)
    {
        setError("Assignment missing variable name.");
        return;
    }

    if (isReservedWord(varName))
    {
        setError("Invalid variable name (reserved word): " + varName);
        return;
    }

    if (expr.length() == 0)
    {
        setError("Assignment missing expression.");
        return;
    }

    Double val = evalExpression(expr);

    if (val == null)
    {
        return;
    }

    setVarValue(varName, val);
}

private void doIf(String s)
{
    StringTokenizer st = new StringTokenizer(s, " ");

    if (!st.hasMoreTokens() || !st.nextToken().equals("IF"))
    {
        setError("Malformed IF statement.");
        return;
    }

    if (!st.hasMoreTokens())
    {
        setError("IF missing variable.");
        return;
    }

    String varName = st.nextToken();

    if (!st.hasMoreTokens() || !st.nextToken().equals("IS"))
    {
        setError("IF missing IS.");
        return;
    }

    if (!st.hasMoreTokens())
    {
        setError("IF missing comparison value.");
        return;
    }

    String valueTok = st.nextToken();

    if (!st.hasMoreTokens() || !st.nextToken().equals("THEN"))
    {
        setError("IF missing THEN.");
        return;
    }

    StringBuilder sb = new StringBuilder();

    while (st.hasMoreTokens())
    {
        sb.append(st.nextToken());

        if (st.hasMoreTokens())
        {
            sb.append(' ');
        }
    }

    String simple = sb.toString().trim();

    if (simple.length() == 0)
    {
        setError("IF THEN missing simple statement.");
        return;
    }

    Double left = getVarValueOrNull(varName);

    if (left == null)
    {
        return;
    }

    Double right = tokenToValueOrNull(valueTok);

    if (right == null)
    {
        return;
    }

    if (left.doubleValue() == right.doubleValue())
    {
        executeStatement(simple);
    }
}

private Double evalExpression(String expr)
{
    StringTokenizer st = new StringTokenizer(expr, " ");

    if (!st.hasMoreTokens())
    {
        setError("Empty expression.");
        return null;
    }

    Double resultVal = tokenToValueOrNull(st.nextToken());

    if (resultVal == null)
    {
        return null;
    }

    double acc = resultVal;

    while (st.hasMoreTokens())
    {
        String op = st.nextToken();

        if (!st.hasMoreTokens())
        {
            setError("Operator without operand in expression: " + expr);
            return null;
        }

        Double rhsVal = tokenToValueOrNull(st.nextToken());

        if (rhsVal == null)
        {
            return null;
        }

        double rhs = rhsVal;

        if (op.equals("+"))
        {
            acc += rhs;
        }
        else if (op.equals("-"))
        {
            acc -= rhs;
        }
        else if (op.equals("*"))
        {
            acc *= rhs;
        }
        else if (op.equals("/"))
        {
            if (rhs == 0.0)
            {
                setError("Division by zero.");
                return null;
            }

            acc /= rhs;
        }
        else
        {
            setError("Unknown operator in expression: " + op);
            return null;
        }
    }

    return acc;
}

private Double tokenToValueOrNull(String tok)
{
    try
    {
        return Double.parseDouble(tok);
    }
    catch (NumberFormatException e)
    {
        return getVarValueOrNull(tok);
    }
}

private ProgramLine getProgramLine(int targetLine)
{
    ProgramLine p = progHead;

    while (p != null)
    {
        if (p.lineNumber == targetLine)
        {
            return p;
        }

        p = p.next;
    }

    return null;
}

private VarNode findVar(String name)
{
    VarNode v = varsHead;

    while (v != null)
    {
        if (v.name.equals(name))
        {
            return v;
        }

        v = v.next;
    }

    return null;
}

private void setVarValue(String name, double value)
{
    VarNode v = findVar(name);

    if (v != null)
    {
        v.value = value;
        return;
    }

    VarNode node = new VarNode(name, value);
    node.next = varsHead;
    varsHead = node;
}

private Double getVarValueOrNull(String name)
{
    if (isReservedWord(name))
    {
        setError("Reserved word used as variable: " + name);
        return null;
    }

    VarNode v = findVar(name);

    if (v == null)
    {
        setError("Undefined variable: " + name);
        return null;
    }

    return v.value;
}

private boolean isReservedWord(String s)
{
    return s.equals("PRINT") ||
           s.equals("GOTO")  ||
           s.equals("IF")    ||
           s.equals("IS")    ||
           s.equals("THEN")  ||
           s.equals("END");
}

private void setError(String msg)
{
    hasError = true;
    errors.setText("Error: " + msg);
}
}
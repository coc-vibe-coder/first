import ast

temp_count = 1

def new_temp():
    global temp_count
    t = f"t{temp_count}"
    temp_count += 1
    return t

def generate_tac(node):
    # Binary operations: +, -, *, /
    if isinstance(node, ast.BinOp):
        left = generate_tac(node.left)
        right = generate_tac(node.right)

        op_map = {
            ast.Add: '+',
            ast.Sub: '-',
            ast.Mult: '*',
            ast.Div: '/'
        }

        op = op_map[type(node.op)]
        t = new_temp()
        print(f"{t} = {left} {op} {right}")
        return t

    # Unary minus
    elif isinstance(node, ast.UnaryOp):
        operand = generate_tac(node.operand)
        t = new_temp()
        print(f"{t} = -{operand}")
        return t

    # Variable (a, b, x)
    elif isinstance(node, ast.Name):
        return node.id

    # Constants (numbers)
    elif isinstance(node, ast.Constant):
        return str(node.value)

    else:
        raise Exception(f"Unsupported node: {type(node)}")

def handle_assignment(expr):
    global temp_count
    temp_count = 1

    lhs, rhs = expr.split('=')
    lhs = lhs.strip()
    rhs = rhs.strip()

    tree = ast.parse(rhs, mode='eval')
    result = generate_tac(tree.body)

    print(f"{lhs} = {result}")

# ─── Run Examples ─────────────────────────────
examples = [
    "result = a + b * c - d",
    "x = (a + b) * (c - d)",
    "y = a * b + c * d - e",
    "z = a + b * (c - d / e)",
    "w = -a + b"
]

for exp in examples:
    print("\nInput:", exp)
    handle_assignment(exp)
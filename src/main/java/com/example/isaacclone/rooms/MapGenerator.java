package com.example.isaacclone.rooms;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


public class MapGenerator {
    private static int MAX_ROOMS = 9; // 初始最大房间数
    private static final int MAX_PATH_LENGTH = 5; // 最大路径长度
    private static final int MIN_ITEM_ROOMS = 1; // 最小道具房数量
    private static final int MAX_ITEM_ROOMS = 2; // 最大道具房数量


    //private List<Room> allRooms = new ArrayList<>();

    private List<Room> allRooms = Collections.synchronizedList(new ArrayList<>());

    public Map<Point, Room> roomGrid = new ConcurrentHashMap<>(); // 用坐标记录房间位置
    private Room startRoom;
    private Room bossRoom;
    private int itemRoomCount = 0;
    private Random random = new Random();

    // 生成完整地图
    public List<Room> generateMap(int floor) {

        MAX_ROOMS = 8 + floor; //最大房间数随层数增加

        //初始化起始房间和中心房间
        initializeStartAndCenterRooms();

        //BFS扩展房间
        bfsExpandRooms();

        //确保关键房间存在
        ensureCriticalRooms();

        //校验并修正地图
        validateAndFixMap();

        //初始化门的连通数据
        setDoorsConnectedRooms();

        for(Map.Entry<Point, Room> entry : roomGrid.entrySet()){
            System.out.println("坐标: ("+entry.getKey().x+","+entry.getKey().y+"),类型: "+entry.getValue().getType());
        }

        return allRooms;
    }

    // 初始化起始房间和中心房间
    private void initializeStartAndCenterRooms() {
        // 统一房间内墙边界（需与 RoomGenerator 保持一致）
        int canvasWidth = 800;
        int canvasHeight = 600;
        int leftWall = Room.marginX;
        int rightWall = canvasWidth - Room.marginX;
        int topWall = Room.marginY;
        int bottomWall = canvasHeight - Room.marginY;

        // 创建起始房间（与其他房间相同边界，避免空气墙/错位）
        startRoom = new Room(1, Room.RoomType.EMPTY, leftWall, rightWall, topWall, bottomWall);
        startRoom.setPos(new Point(0, 0));
        startRoom.getDoors().clear();
        startRoom.setHasBeenPassed(true);
        Door startRoomDoor = new Door(Direction.RIGHT);
        startRoom.getDoors().add(startRoomDoor);
        allRooms.add(startRoom);
        roomGrid.put(new Point(0, 0), startRoom);

        // 创建中心房间（与起始房间相连）
        Room centerRoom = new Room(2, Room.RoomType.NORMAL, leftWall, rightWall, topWall, bottomWall);
        centerRoom.setPos(new Point(1, 0));
        centerRoom.getDoors().clear();
        Door centerRoomDoor = new Door(Direction.LEFT);
        centerRoom.getDoors().add(centerRoomDoor);
        allRooms.add(centerRoom);
        roomGrid.put(new Point(1, 0), centerRoom);

        // 记录房间编号
        RoomGenerator.resetRoomNumbering();
        RoomGenerator.currentRoomNumber = 3;
    }

    // BFS扩展房间
    private void bfsExpandRooms() {
        Queue<Point> queue = new LinkedList<>();
        Map<Point, Integer> pathLength = new HashMap<>();

        // 从中心房间开始扩展
        Point centerPoint = new Point(1, 0);
        queue.add(centerPoint);
        pathLength.put(centerPoint, 0);

        while (!queue.isEmpty() && allRooms.size() < MAX_ROOMS) {
            Point currentPoint = queue.poll();
            Room currentRoom = roomGrid.get(currentPoint);

            // 添加null检查
            if (currentRoom == null) {
                continue;  // 如果房间不存在，跳过当前循环
            }

            int currentPathLength = pathLength.get(currentPoint);

            // 如果当前路径太长，停止扩展
            if (currentPathLength >= MAX_PATH_LENGTH) {
                continue;
            }

            // 尝试向四个方向扩展
            List<Direction> directions = Arrays.asList(com.example.isaacclone.rooms.Direction.values());
            Collections.shuffle(directions); // 随机顺序尝试

            for (Direction dir : directions) {
                // 检查是否已达到最大房间数
                if (allRooms.size() >= MAX_ROOMS) {
                    break;
                }

                Point newPoint = currentPoint.getAdjacent(dir);
                // 检查该位置是否已有房间
                if (roomGrid.containsKey(newPoint)) {
                    continue;
                }

                // 确定新房间类型
                Room.RoomType newRoomType = determineRoomType();
                if (newRoomType == null) {
                    continue;
                }

                // 创建新房间
                Room newRoom = RoomGenerator.generateRandomRoom();
                newRoom.setPos(newPoint);
                newRoom.setType(newRoomType);
                newRoom.getDoors().clear();

                // 添加与当前房间连接的门
                Door newRoomDoor = new Door(dir.getOpposite());
                newRoom.getDoors().add(newRoomDoor);

                // 给当前房间添加对应方向的门
                Door currentRoomDoor = new Door(dir);
                currentRoom.getDoors().add(currentRoomDoor);

                // 添加到集合中
                allRooms.add(newRoom);
                roomGrid.put(newPoint, newRoom);
                queue.add(newPoint);
                pathLength.put(newPoint, currentPathLength + 1);

                // 处理首领房
                if (newRoomType == Room.RoomType.BOSS) {
                    bossRoom = newRoom;
                    // 首领房只留一个入口
                    newRoom.getDoors().clear();
                    newRoom.getDoors().add(newRoomDoor);
                    //return; // 生成首领房后停止扩展
                }

                // 计数道具房
                if (newRoomType == Room.RoomType.TREASURE) {
                    itemRoomCount++;
                }
            }
        }
    }
    // 确定新房间类型
    private Room.RoomType determineRoomType() {
        // 如果还没有首领房，且房间数量足够多，有概率生成首领房
        if (bossRoom == null && allRooms.size() > MAX_ROOMS * 0.7) {
            if (random.nextInt(100) < 40) { // 40%
                return Room.RoomType.BOSS;
            }
        }

        // 控制道具房数量
        if (itemRoomCount >= MAX_ITEM_ROOMS) {
            // 已达到最大道具房数量，不再生成
            int rand = random.nextInt(100);
            if (rand < 80) return Room.RoomType.NORMAL;
            else if (rand < 90) return Room.RoomType.SHOP;
            else return Room.RoomType.SECRET;
        }

        // 概率分布
        int rand = random.nextInt(100);
        if (rand < 70) return Room.RoomType.NORMAL;
        else if (rand < 80) return Room.RoomType.TREASURE;
        else if (rand < 90) return Room.RoomType.SHOP;
        else return Room.RoomType.SECRET;
    }

    // 确保关键房间存在
    private void ensureCriticalRooms() {
        // 如果没有首领房，强制生成一个
        if (bossRoom == null) {
            // 找到合适的位置生成首领房
            Optional<Point> farthestPoint = findFarthestRoom();
            if (farthestPoint.isPresent()) {
                System.out.println("正在强制创建BOSS房");
                Point farPoint = farthestPoint.get();
                Room farRoom = roomGrid.get(farPoint);

                // 将最远的房间改为首领房
                farRoom.setType(Room.RoomType.BOSS);
                bossRoom = farRoom;
                // 首领房只保留一个入口
                if (farRoom.getDoors().size() > 1) {
                    Door firstDoor = farRoom.getDoors().get(0);
                    farRoom.getDoors().clear();
                    farRoom.getDoors().add(firstDoor);
                }
            }
        }

        // 确保有足够的道具房
        while (itemRoomCount < MIN_ITEM_ROOMS) {
            Optional<Room> normalRoom = allRooms.stream()
                    .filter(r -> r.getType() == Room.RoomType.NORMAL)
                    .findAny();

            if (normalRoom.isPresent()) {
                normalRoom.get().setType(Room.RoomType.TREASURE);
                itemRoomCount++;
            } else {
                break; // 无法找到合适的房间转化
            }
        }
    }

    // 找到最远的房间
    private Optional<Point> findFarthestRoom() {
//        Point centerPoint = new Point(1, 0);
//        return roomGrid.keySet().stream()
//                .max(Comparator.comparingInt(p ->
//                        Math.abs(p.x - centerPoint.x) + Math.abs(p.y - centerPoint.y)));
        Point centerPoint = new Point(1, 0);
        List<Point> allPoints = new ArrayList<>(roomGrid.keySet());

        // 处理极端情况
        if (allPoints.isEmpty()) {
            return Optional.of(centerPoint); // 返回中心房间
        }

        //计算所有房间到中心的距离，并记录最大距离
        Map<Point, Integer> distanceMap = new HashMap<>();
        int maxDistance = 0;
        for (Point p : allPoints) {
            int distance = Math.abs(p.x - centerPoint.x) + Math.abs(p.y - centerPoint.y);
            distanceMap.put(p, distance);
            if (distance > maxDistance) {
                maxDistance = distance;
            }
        }

        //筛选出所有距离等于最大距离的房间
        int finalMaxDistance = maxDistance;
        List<Point> farthestPoints = distanceMap.entrySet().stream()
                .filter(entry -> entry.getValue() == finalMaxDistance)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        //从最远房间中随机选择一个
        int randomIndex = random.nextInt(farthestPoints.size());
        return Optional.of(farthestPoints.get(randomIndex));
    }
    // 校验并修正地图
    private void validateAndFixMap() {
        // 检查连通性
        Set<Room> reachableRooms = findReachableRooms(startRoom);

        List<Room>allRoomsCopy = new ArrayList<>(allRooms);

        List<Room> unreachable = allRoomsCopy.stream()
                .filter(room -> !reachableRooms.contains(room))
                .collect(Collectors.toList());

        // 移除不可达房间
        allRooms.removeAll(unreachable);
        unreachable.forEach(room ->
                roomGrid.values().removeIf(r -> r.getRoomNumber() == room.getRoomNumber()));
    }

    // 查找从起始房间可达的所有房间 √
    private Set<Room> findReachableRooms(Room start) {
        Set<Room> visited = new HashSet<>();
        Queue<Room> queue = new LinkedList<>();

        visited.add(start);
        queue.add(start);

        List<Room>roomsCopy = new ArrayList<>(allRooms);

        while (!queue.isEmpty()) {
            Room current = queue.poll();
            // 查找相邻房间
            for (Room room : roomsCopy) {
                if (!visited.contains(room) && areRoomsConnected(current, room)) {
                    visited.add(room);
                    queue.add(room);
                }
            }
        }
        return visited;
    }

    // 检查两个房间是否相连 √
    public static boolean areRoomsConnected(Room a, Room b) {
        // 添加空值检查，防止NullPointerException
        if (a == null || b == null || a.getPos() == null || b.getPos() == null) {
            return false;
        }
        
        // 根据门的位置和房间坐标判断
        for(Door doora : a.getDoors()) {
            Point adjacentPoint = a.getPos().getAdjacent(doora.getPosition());
            if(adjacentPoint != null && adjacentPoint.equals(b.getPos())){
                return true;
            }
        }
        return false;
    }

    public void clearMap()
    {
        allRooms.clear();
        roomGrid.clear();
        bossRoom = null;
        startRoom = null;
        itemRoomCount = 0;
    }

    private void setDoorsConnectedRooms() {
        for(Room room : allRooms) {
            for(Door door : room.getDoors()) {
                door.connectedRooms.put(door.getPosition().getOpposite(),room);
                door.connectedRooms.put(door.getPosition(),(roomGrid.get(room.getPos().getAdjacent(door.getPosition()))));
                door.setUpImage(room, door.connectedRooms.get(door.getPosition()));
//                System.out.println(door.getPosition()+":");
//                // 调试用
//                for (Map.Entry<Direction, Room> entry : door.connectedRooms.entrySet()) {
//                    System.out.println("键：" + entry.getKey() + "，值：" + entry.getValue().getPos().x+","+entry.getValue().getPos().y);
//                }
            }
        }
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Room getBossRoom() {
        return bossRoom;
    }

    public List<Room> getAllRooms() {
        return allRooms;
    }
}